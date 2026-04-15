// pages/stage/stage.ts
const _app = getApp<IAppOption>();

Page({
  data: {
    statusBarHeight: 20,
    navBarHeight: 44,
    stages: [] as any[],
    expandedStage: -1
  },

  onLoad() {
    const systemInfo = wx.getSystemInfoSync();
    const menuButtonInfo = wx.getMenuButtonBoundingClientRect();
    this.setData({
      statusBarHeight: systemInfo.statusBarHeight,
      navBarHeight: (menuButtonInfo.top - systemInfo.statusBarHeight) * 2 + menuButtonInfo.height
    });
    this.loadStages();
  },

  onShow() {
    this.loadStages();
  },

  loadStages() {
    const baseUrl = _app.globalData.baseUrl;
    wx.request({
      url: baseUrl.replace('/api/', '') + '/stage/list',
      method: 'GET',
      success: (res: any) => {
        if (res.statusCode === 200 && Array.isArray(res.data)) {
          this.setData({ stages: res.data });
        }
      },
    });
  },

  toggleExpand(e: any) {
    const stageId = e.currentTarget.dataset.id;
    this.setData({
      expandedStage: this.data.expandedStage === stageId ? -1 : stageId
    });
  }
})