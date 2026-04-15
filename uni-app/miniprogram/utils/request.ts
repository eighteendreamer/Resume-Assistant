/**
 * 微信小程序网络请求封装
 * 支持自动携带Token、统一错误处理
 */

// 获取全局配置
const app = getApp<IAppOption>()

interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  header?: any
}

/**
 * 封装微信小程序请求
 * @param options 请求配置 {url, method, data, header}
 * @returns Promise
 */
export function request<T = any>(options: RequestOptions): Promise<T> {
  // 获取本地存储的Token
  const token = wx.getStorageSync('userToken')
  
  return new Promise((resolve, reject) => {
    // 确保URL格式正确
    const baseUrl = app.globalData.baseUrl
    const url = options.url.startsWith('/') ? baseUrl + options.url : baseUrl + '/' + options.url
    
    wx.request({
      url: url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token || '',
        ...options.header
      },
      success: (res: any) => {
        console.log('请求返回：', res.data)
        
        if (res.data.code === 200) {
          resolve(res.data.data)
        } else {
          // Token失效，跳转登录
          if (res.data.code === 401) {
            wx.removeStorageSync('userToken')
            wx.showToast({
              title: '登录已过期',
              icon: 'none'
            })
            // 可以跳转到登录页或重新登录
            setTimeout(() => {
              const app = getApp<IAppOption>()
              if (app.doLogin) {
                app.doLogin()
              }
            }, 1500)
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            })
          }
          reject(new Error(res.data.message || '请求失败'))
        }
      },
      fail: (err) => {
        console.error('请求失败：', err)
        wx.showToast({
          title: '网络异常，请检查后端服务',
          icon: 'none'
        })
        reject(new Error('网络异常：' + err.errMsg))
      }
    })
  })
}

/**
 * GET请求
 */
export function get<T = any>(url: string, data?: any): Promise<T> {
  return request<T>({ url, method: 'GET', data })
}

/**
 * POST请求
 */
export function post<T = any>(url: string, data?: any): Promise<T> {
  return request<T>({ url, method: 'POST', data })
}

/**
 * PUT请求
 */
export function put<T = any>(url: string, data?: any): Promise<T> {
  return request<T>({ url, method: 'PUT', data })
}

/**
 * DELETE请求
 */
export function del<T = any>(url: string, data?: any): Promise<T> {
  return request<T>({ url, method: 'DELETE', data })
}
