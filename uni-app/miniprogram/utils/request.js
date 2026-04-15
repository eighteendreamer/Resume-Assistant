"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.del = exports.put = exports.post = exports.get = exports.request = void 0;

const app = getApp();

function request(options) {
    const token = wx.getStorageSync('userToken');
    return new Promise((resolve, reject) => {
        const baseUrl = app.globalData.baseUrl;
        const url = options.url.startsWith('/') ? baseUrl + options.url : baseUrl + '/' + options.url;
        wx.request({
            url: url,
            method: options.method || 'GET',
            data: options.data || {},
            header: Object.assign({ 'Content-Type': 'application/json', 'Authorization': token || '' }, options.header),
            success: (res) => {
                console.log('请求返回：', res.data);
                if (res.data.code === 200) {
                    resolve(res.data.data);
                }
                else {
                    if (res.data.code === 401) {
                        wx.removeStorageSync('userToken');
                        wx.showToast({
                            title: '登录已过期',
                            icon: 'none'
                        });
                        setTimeout(() => {
                            const app = getApp();
                            if (app.doLogin) {
                                app.doLogin();
                            }
                        }, 1500);
                    }
                    else {
                        wx.showToast({
                            title: res.data.message || '请求失败',
                            icon: 'none'
                        });
                    }
                    reject(new Error(res.data.message || '请求失败'));
                }
            },
            fail: (err) => {
                console.error('请求失败：', err);
                wx.showToast({
                    title: '网络异常，请检查后端服务',
                    icon: 'none'
                });
                reject(new Error('网络异常：' + err.errMsg));
            }
        });
    });
}
exports.request = request;

function get(url, data) {
    return request({ url, method: 'GET', data });
}
exports.get = get;

function post(url, data) {
    return request({ url, method: 'POST', data });
}
exports.post = post;

function put(url, data) {
    return request({ url, method: 'PUT', data });
}
exports.put = put;

function del(url, data) {
    return request({ url, method: 'DELETE', data });
}
exports.del = del;
