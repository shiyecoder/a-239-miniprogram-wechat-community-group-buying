// 我的页面
const app = getApp()

Page({
  data: {
    isLogin: false,
    isLeader: false,
    userInfo: {},
    avatarUrl: '/images/default-avatar.png',
    roleText: '',
    orderCounts: { unpaid: 0, unshipped: 0, unreceived: 0, grouping: 0 },
    leaderStats: { todayOrders: 0, todaySales: '0.00', totalCommission: '0.00', totalOrders: 0 }
  },

  onShow() {
    this.checkLogin()
  },

  checkLogin() {
    const userInfo = wx.getStorageSync('user')
    if (userInfo) {
      let avatarUrl = '/images/default-avatar.png'
      if (userInfo.avatar) {
        avatarUrl = userInfo.avatar.startsWith('http') ? userInfo.avatar : app.globalData.uploadUrl + userInfo.avatar
      }
      const isLeader = userInfo.roleName === '团长' || userInfo.userType === 2
      this.setData({
        isLogin: true,
        userInfo: userInfo,
        avatarUrl,
        isLeader,
        roleText: userInfo.roleName || '普通用户'
      })
      this.loadOrderCounts()
      if (isLeader) {
        this.loadLeaderStats()
      }
    } else {
      this.setData({
        isLogin: false, userInfo: {}, avatarUrl: '/images/default-avatar.png',
        isLeader: false, leaderStats: { todayOrders: 0, todaySales: '0.00', totalCommission: '0.00', totalOrders: 0 }
      })
    }
  },

  async loadOrderCounts() {
    const userInfo = this.data.userInfo
    const statuses = [0, 1, 2, 6]
    const keys = ['unpaid', 'unshipped', 'unreceived', 'grouping']
    for (let i = 0; i < statuses.length; i++) {
      try {
        const res = await app.request({
          url: '/order/list',
          data: { pageNum: 1, pageSize: 1, userId: userInfo.id, status: statuses[i] }
        })
        this.setData({ ['orderCounts.' + keys[i]]: res.data.total || 0 })
      } catch (e) { console.error(e) }
    }
  },

  async loadLeaderStats() {
    const userInfo = this.data.userInfo
    if (!userInfo || !userInfo.id) return
    try {
      const res = await app.request({
        url: '/order/list',
        data: { pageNum: 1, pageSize: 999, leaderId: userInfo.id }
      })
      const orders = res.data.list || []
      const totalOrders = res.data.total || 0
      const today = new Date()
      const todayStr = today.getFullYear() + '-' +
        String(today.getMonth() + 1).padStart(2, '0') + '-' +
        String(today.getDate()).padStart(2, '0')
      let todayOrders = 0
      let todaySales = 0
      orders.forEach(o => {
        if (o.createTime && o.createTime.startsWith(todayStr)) {
          todayOrders++
          todaySales += parseFloat(o.totalAmount || 0)
        }
      })
      this.setData({
        'leaderStats.todayOrders': todayOrders,
        'leaderStats.todaySales': todaySales.toFixed(2),
        'leaderStats.totalOrders': totalOrders
      })
    } catch (e) { console.error(e) }
    try {
      const res = await app.request({
        url: '/commission/list/' + userInfo.id,
        data: { pageNum: 1, pageSize: 999 }
      })
      const commissions = res.data.list || res.data || []
      let total = 0
      commissions.forEach(c => { total += (c.amount || 0) })
      this.setData({ 'leaderStats.totalCommission': total.toFixed(2) })
    } catch (e) { console.error(e) }
  },

  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  },

  goOrderList(e) {
    if (!wx.getStorageSync('user')) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => wx.navigateTo({ url: '/pages/login/login' }), 1000)
      return
    }
    const tab = e.currentTarget.dataset.tab
    wx.navigateTo({ url: '/pages/order/list?tab=' + tab })
  },

  goPage(e) {
    if (!wx.getStorageSync('user')) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => wx.navigateTo({ url: '/pages/login/login' }), 1000)
      return
    }
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },

  about() {
    wx.showModal({
      title: '关于我们',
      content: '保定市莲池区社区团购系统 v1.0\n便捷的社区团购平台，为莲池区居民提供优质的团购服务。',
      showCancel: false
    })
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('user')
          wx.removeStorageSync('menus')
          this.setData({
            isLogin: false,
            userInfo: {},
            avatarUrl: '/images/default-avatar.png',
            isLeader: false,
            orderCounts: { unpaid: 0, unshipped: 0, unreceived: 0, grouping: 0 },
            leaderStats: { todayOrders: 0, todaySales: '0.00', totalCommission: '0.00', totalOrders: 0 }
          })
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
