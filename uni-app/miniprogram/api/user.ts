/**
 * 用户相关API
 */
import { request } from '../utils/request'

/**
 * 用户信息接口
 */
export interface UserInfo {
  userId: number
  userName: string
  userAccount?: string
  userImg?: string
  stageId?: number
  openid: string
  age?: number
  gender?: string
  specialties?: string
  hobbies?: string
}

/**
 * 获取当前登录用户信息
 */
export function getUserInfo(): Promise<UserInfo> {
  return request<UserInfo>({
    url: '/user/info',
    method: 'GET'
  })
}

/**
 * 获取用户列表
 */
export function getUserList(): Promise<UserInfo[]> {
  return request<UserInfo[]>({
    url: '/user/list',
    method: 'GET'
  })
}

/**
 * 更新用户信息
 */
export function updateUser(user: Partial<UserInfo>): Promise<boolean> {
  return request<boolean>({
    url: '/user/update',
    method: 'PUT',
    data: user
  })
}

/**
 * 上传用户头像
 */
export function uploadAvatar(filePath: string): Promise<string> {
  return new Promise((resolve, reject) => {
    const app = getApp<IAppOption>()
    const token = wx.getStorageSync('userToken')
    
    wx.uploadFile({
      url: app.globalData.baseUrl + '/user/uploadAvatar',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': token || ''
      },
      success: (res) => {
        console.log('头像上传返回：', res.data)
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          resolve(data.data)
        } else {
          wx.showToast({
            title: data.message || '上传失败',
            icon: 'none'
          })
          reject(new Error(data.message || '上传失败'))
        }
      },
      fail: (err) => {
        console.error('头像上传失败：', err)
        wx.showToast({
          title: '上传失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

/**
 * 更新用户资料
 */
export function updateProfile(user: Partial<UserInfo>): Promise<string> {
  return request<string>({
    url: '/user/updateProfile',
    method: 'PUT',
    data: user
  })
}
