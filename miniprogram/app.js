// app.js - 小程序入口文件
App({
  globalData: {
    // 后端接口地址，开发时使用本地地址
    baseUrl: 'http://192.168.1.212:8081/api',
    uploadUrl: 'http://192.168.1.212:8081',
    userInfo: null
  },

  onLaunch() {
    const user = wx.getStorageSync('user')
    if (user) {
      this.globalData.userInfo = user
      wx.switchTab({ url: '/pages/index/index' })
    }
  },

  /**
   * 封装请求方法
   */
  request(options) {
    const that = this
    // 清除空字符串/null/undefined参数，避免后端类型转换异常
    const cleanedData = {}
    if (options.data) {
      Object.keys(options.data).forEach(key => {
        const val = options.data[key]
        if (val !== '' && val !== null && val !== undefined) {
          cleanedData[key] = val
        }
      })
    }
    return new Promise((resolve, reject) => {
      wx.request({
        url: that.globalData.baseUrl + options.url,
        method: options.method || 'GET',
        data: cleanedData,
        header: {
          'Content-Type': 'application/json'
        },
        success(res) {
          if (res.data.code === 200) {
            resolve(res.data)
          } else {
            wx.showToast({ title: res.data.msg || '请求失败', icon: 'none' })
            reject(res.data)
          }
        },
        fail(err) {
          wx.showToast({ title: '网络错误', icon: 'none' })
          reject(err)
        }
      })
    })
  },

  /**
   * 格式化时间
   */
  formatTime(dateStr) {
    if (!dateStr) return ''
    const d = new Date(dateStr)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const hour = String(d.getHours()).padStart(2, '0')
    const min = String(d.getMinutes()).padStart(2, '0')
    const sec = String(d.getSeconds()).padStart(2, '0')
    return `${year}-${month}-${day} ${hour}:${min}:${sec}`
  },

  /**
   * 检查登录状态
   */
  checkLogin() {
    const user = wx.getStorageSync('user')
    if (!user) {
      wx.navigateTo({ url: '/pages/login/login' })
      return false
    }
    return true
  }
})
