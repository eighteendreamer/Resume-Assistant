const app = getApp<IAppOption>()

interface Message {
  role: 'user' | 'assistant'
  content: string
}

interface DocumentItem {
  filename: string
  original_filename: string
  size: number
  extension: string
  extensionUpper?: string
  sizeFormatted?: string
}

Page({
  data: {
    statusBarHeight: 20,
    navBarHeight: 44,
    // Tab 切换: 0=智能问答, 1=论文评估, 2=文档管理
    currentTab: 0 as number,
    tabs: ['智能问答', '论文评估', '文档管理'] as string[],

    // 智能问答数据
    messages: [] as Message[],
    inputText: '',
    isLoading: false,

    // 论文评估数据
    evaluating: false,
    evaluationResult: '' as string,
    selectedFileName: '' as string,
    showFilePicker: false,

    // 文档管理数据
    documents: [] as DocumentItem[],
    loadingDocs: false,
  },

  onLoad() {
    const systemInfo = wx.getSystemInfoSync()
    const menuButtonInfo = wx.getMenuButtonBoundingClientRect()
    this.setData({
      statusBarHeight: systemInfo.statusBarHeight,
      navBarHeight: (menuButtonInfo.top - systemInfo.statusBarHeight) * 2 + menuButtonInfo.height
    })
    this.loadDocuments()
  },

  onShow() {
    if (this.data.currentTab === 2) {
      this.loadDocuments()
    }
  },

  // ========== Tab 切换 ==========
  switchTab(e: any) {
    const tab = e.currentTarget.dataset.tab as number
    this.setData({ currentTab: tab })
    if (tab === 2) {
      this.loadDocuments()
    }
  },

  // ========== 智能问答 ==========
  onInputChange(e: any) {
    this.setData({ inputText: e.detail.value })
  },

  sendMessage() {
    const text = this.data.inputText.trim()
    if (!text || this.data.isLoading) return

    const userMsg: Message = { role: 'user', content: text }
    const messages = [...this.data.messages, userMsg]

    this.setData({
      messages,
      inputText: '',
      isLoading: true
    })

    const aiUrl = _app.globalData.aiBaseUrl
    wx.request({
      url: `${aiUrl}/api/chat`,
      method: 'POST',
      header: { 'content-type': 'application/json' },
      data: { query: text, model: 'qwen2.5-omni-7b' },
      success: (res: any) => {
        let assistantContent = '抱歉，AI 服务暂时不可用，请稍后重试。'
        if (res.statusCode === 200 && res.data && res.data.response) {
          assistantContent = res.data.response
        } else if (res.statusCode === 200 && res.data && res.data.error) {
          assistantContent = `错误: ${res.data.error}`
        }

        this.setData({
          messages: [...this.data.messages, { role: 'assistant', content: assistantContent }],
          isLoading: false
        })
        this.scrollToBottom()
      },
      fail: () => {
        this.setData({
          messages: [...this.data.messages, { role: 'assistant', content: '网络请求失败，请检查 AI Agent 服务是否启动 (端口5000)' }],
          isLoading: false
        })
        this.scrollToBottom()
      }
    })
  },

  scrollToBottom() {
    setTimeout(() => {
      wx.createSelectorQuery().select('#chat-scroll').scrollOffset((scrollRes) => {
        // scroll to bottom handled by scroll-into-view in wxml
      }).exec()
    }, 100)
  },

  // ========== 论文评估 ==========
  chooseFileForEvaluation() {
    wx.chooseMessageFile({
      count: 1,
      type: 'file',
      extension: ['doc', 'docx', 'pdf'],
      success: (res: any) => {
        const file = res.tempFiles[0]
        this.uploadAndEvaluate(file)
      },
      fail: (err: any) => {
        console.log('choose file failed', err)
      }
    })
  },

  uploadAndEvaluate(file: any) {
    this.setData({ evaluating: true, evaluationResult: '', selectedFileName: file.name })

    // 先上传文件到 AI Agent
    const aiUrl = _app.globalData.aiBaseUrl
    wx.uploadFile({
      url: `${aiUrl}/api/upload`,
      filePath: file.path,
      name: 'file',
      success: (uploadRes: any) => {
        let uploadData: any = null
        try {
          uploadData = JSON.parse(uploadRes.data)
        } catch (e) {
          uploadData = {}
        }

        if (uploadData.filename) {
          // 上传成功后调用评估接口
          wx.request({
            url: `${aiUrl}/api/evaluate/paper`,
            method: 'POST',
            header: { 'content-type': 'application/json' },
            data: {
              attachmentName: file.name,
              attachmentUrl: uploadData.filename
            },
            success: (evalRes: any) => {
              if (evalRes.statusCode === 200 && evalRes.data && evalRes.data.evaluation) {
                this.setData({
                  evaluationResult: evalRes.data.evaluation,
                  evaluating: false
                })
              } else {
                const errMsg = evalRes.data?.error || '评估失败'
                this.setData({
                  evaluationResult: `评估出错: ${errMsg}`,
                  evaluating: false
                })
              }
            },
            fail: () => {
              this.setData({
                evaluationResult: '评估请求失败，请检查 AI Agent 服务是否启动',
                evaluating: false
              })
            }
          })
        } else {
          const errMsg = uploadData?.error || '文件上传失败'
          this.setData({
            evaluationResult: `上传失败: ${errMsg}`,
            evaluating: false
          })
        }
      },
      fail: () => {
        this.setData({
          evaluationResult: '文件上传失败，请检查 AI Agent 服务是否启动',
          evaluating: false
        })
      }
    })
  },

  clearEvaluation() {
    this.setData({ evaluationResult: '', selectedFileName: '' })
  },

  // ========== 文档管理 ==========
  loadDocuments() {
    this.setData({ loadingDocs: true })
    const aiUrl = _app.globalData.aiBaseUrl
    wx.request({
      url: `${aiUrl}/api/documents`,
      method: 'GET',
      success: (res: any) => {
        if (res.statusCode === 200 && res.data && res.data.documents) {
          // 处理文档数据，添加格式化的字段
          const documents = res.data.documents.map((doc: DocumentItem) => ({
            ...doc,
            extensionUpper: doc.extension.toUpperCase(),
            sizeFormatted: this.formatFileSize(doc.size)
          }))
          this.setData({ documents, loadingDocs: false })
        } else {
          this.setData({ documents: [], loadingDocs: false })
        }
      },
      fail: () => {
        this.setData({ documents: [], loadingDocs: false })
      }
    })
  },

  deleteDocument(e: any) {
    const filename = e.currentTarget.dataset.filename
    const originalName = e.currentTarget.dataset.original
    wx.showModal({
      title: '确认删除',
      content: `确定要删除 "${originalName}" 吗？`,
      success: (modalRes: any) => {
        if (modalRes.confirm) {
          const aiUrl = _app.globalData.aiBaseUrl
          wx.request({
            url: `${aiUrl}/api/documents/${encodeURIComponent(filename)}`,
            method: 'DELETE',
            success: (res: any) => {
              wx.showToast({ title: '删除成功', icon: 'success' })
              this.loadDocuments()
            },
            fail: () => {
              wx.showToast({ title: '删除失败', icon: 'none' })
            }
          })
        }
      }
    })
  },

  formatFileSize(bytes: number): string {
    if (bytes < 1024) return bytes + ' B'
    else if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
    else return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  }
})
