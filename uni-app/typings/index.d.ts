/// <reference path="./types/index.d.ts" />

interface IAppOption {
  globalData: {
    userInfo: WechatMiniprogram.UserInfo | null
    baseUrl: string
    aiBaseUrl: string
  }
  getUserInfo: () => void
}