// 团长中心页
const app = getApp()

Page({
  data: {
    leaderInfo: {},
    stats: { todayOrders: 0, todaySales: '0.00', totalCommission: '0.00', totalOrders: 0 },
    recentOrders: []
  },

  onShow() {
    this.loadLeaderInfo()
    this.loadStats()
    this.loadRecentOrders()
  },

  async loadLeaderInfo() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    try {
      const res = await app.request({ url: '/leader/user/' + userInfo.id })
      if (res.data) {
        this.setData({ leaderInfo: res.data })
      }
    } catch (e) { console.error(e) }
  },

  async loadStats() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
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
        'stats.todayOrders': todayOrders,
        'stats.todaySales': todaySales.toFixed(2),
        'stats.totalOrders': totalOrders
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
      this.setData({ 'stats.totalCommission': total.toFixed(2) })
    } catch (e) { console.error(e) }
  },

  async loadRecentOrders() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    try {
      const res = await app.request({
        url: '/order/list',
        data: { pageNum: 1, pageSize: 5, leaderId: userInfo.id }
      })
      const statusText = { 0: '待付款', 1: '待发货', 2: '待自提', 3: '已完成', 4: '已取消', 5: '退款中', 6: '待成团' }
      const list = (res.data.list || []).map(o => ({
        ...o,
        statusText: statusText[o.status] || '未知'
      }))
      this.setData({ recentOrders: list })
    } catch (e) { console.error(e) }
  },

  goPage(e) {
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },

  goOrderDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id })
  }
})
