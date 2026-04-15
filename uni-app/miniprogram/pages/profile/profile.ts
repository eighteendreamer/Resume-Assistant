import { getUserInfo, UserInfo, uploadAvatar } from '../../api/user'

Page({
  data: {
    userInfo: {
      avatarUrl: '/images/avatar.jpg',
      name: '加载中...',
      age: 0,
      gender: '未设置',
      specialties: '暂无',
      hobbies: '暂无'
    },
    loginUserInfo: null as UserInfo | null,
    hasToken: false
  },

  onLoad() {
    this.checkLoginStatus()
  },

  onShow() {
    // 每次显示页面时检查登录状态
    this.checkLoginStatus()
  },

  /**
   * 检查登录状态
   */
  checkLoginStatus() {
    const token = wx.getStorageSync('userToken')
    this.setData({
      hasToken: !!token
    })

    if (token) {
      this.loadUserInfo()
    }
  },

  /**
   * 加载用户信息
   */
  async loadUserInfo() {
    try {
      wx.showLoading({ title: '加载中...' })
      const userInfo = await getUserInfo()
      
      // 从数据库获取所有用户信息
      this.setData({
        loginUserInfo: userInfo,
        'userInfo.name': userInfo.userName || '微信用户',
        'userInfo.avatarUrl': userInfo.userImg || '/images/avatar.jpg',
        'userInfo.age': userInfo.age || "",
        'userInfo.gender': userInfo.gender || '未设置',
        'userInfo.specialties': userInfo.specialties || '暂无',
        'userInfo.hobbies': userInfo.hobbies || '暂无',
        hasToken: true
      })
      
      console.log('用户信息：', userInfo)
      wx.hideLoading()
      
      wx.showToast({
        title: '加载成功',
        icon: 'success',
        duration: 1000
      })
    } catch (err: any) {
      console.error('获取用户信息失败：', err)
      wx.hideLoading()
      wx.showToast({
        title: '获取用户信息失败',
        icon: 'none'
      })
    }
  },

  /**
   * 重新登录
   */
  async reLogin() {
    try {
      wx.showLoading({ title: '登录中...' })
      const app = getApp<IAppOption>()
      await app.doLogin()
      wx.hideLoading()
      
      // 登录成功后重新加载用户信息
      this.checkLoginStatus()
    } catch (err) {
      wx.hideLoading()
    }
  },

  /**
   * 退出登录
   */
  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('userToken')
          this.setData({
            hasToken: false,
            loginUserInfo: null,
            'userInfo.name': '未登录',
            'userInfo.avatarUrl': '/images/avatar.jpg'
          })
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          })
        }
      }
    })
  },

  /**
   * 选择并上传头像
   */
  async chooseAvatar() {
    try {
      // 选择图片
      const res = await wx.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera']
      })
      
      const filePath = res.tempFilePaths[0]
      
      // 上传头像
      wx.showLoading({ title: '上传中...' })
      const avatarUrl = await uploadAvatar(filePath)
      
      // 更新页面显示
      this.setData({
        'userInfo.avatarUrl': avatarUrl
      })
      
      wx.hideLoading()
      wx.showToast({
        title: '头像上传成功',
        icon: 'success'
      })
      
      // 重新加载用户信息
      this.loadUserInfo()
    } catch (err: any) {
      console.error('头像上传失败：', err)
      wx.hideLoading()
    }
  }
})
