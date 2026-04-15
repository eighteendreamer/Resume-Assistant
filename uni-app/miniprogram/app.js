"use strict";
App({
  globalData: {
    userInfo: null,
    // baseUrl: "https://bs.pantoria.cn",
    baseUrl: "http://127.0.0.1:8032",
    // aiBaseUrl: "https://bsagent.pantoria.cn",
    aiBaseUrl: "http://127.0.0.1:5000",
  },
    onLaunch() {
        console.log("小程序启动");
        this.checkAndLogin();
    },
    onShow() {
        console.log("打开小程序");
    },
    onHide() {
        console.log("隐藏小程序");
    },
    getUserInfo() {
        wx.getUserProfile({
            desc: "用于完善个人资料",
            success: (res) => {
                this.globalData.userInfo = res.userInfo;
            },
            fail: (err) => {
                console.warn("getUserProfile failed:", err);
            },
        });
    },
    async checkAndLogin() {
        try {
            const token = wx.getStorageSync('userToken');
            if (token) {
                console.log('已有Token，跳过登录');
                return;
            }
            console.log('无Token，执行登录');
            await this.doLogin();
        }
        catch (err) {
            console.error('登录流程异常：', err);
            wx.showToast({
                title: '登录失败：' + (err.message || '未知错误'),
                icon: 'none',
                duration: 2000
            });
        }
    },
    async doLogin() {
        try {
            const loginRes = await wx.login({ timeout: 5000 });
            if (loginRes.errMsg !== 'login:ok') {
                throw new Error('获取code失败');
            }
            const code = loginRes.code;
            console.log('获取到code：', code);
            const res = await new Promise((resolve, reject) => {
                wx.request({
                    url: this.globalData.baseUrl + '/user/login',
                    method: 'POST',
                    data: { code: code },
                    header: {
                        'Content-Type': 'application/json'
                    },
                    success: (res) => {
                        console.log('后端返回结果：', res.data);
                        if (res.data.code === 200) {
                            resolve(res.data);
                        }
                        else {
                            reject(new Error(res.data.message || '登录失败'));
                        }
                    },
                    fail: (err) => {
                        reject(new Error('网络异常：' + err.errMsg));
                    }
                });
            });
            if (!res.data) {
                throw new Error('登录成功但未获取到Token');
            }
            wx.setStorageSync('userToken', res.data);
            console.log('Token已保存：', res.data);
            wx.showToast({
                title: '登录成功',
                icon: 'success',
                duration: 1500
            });
        }
        catch (err) {
            console.error('登录失败：', err);
            wx.showToast({
                title: err.message || '登录失败',
                icon: 'none',
                duration: 2000
            });
            throw err;
        }
    }
});
