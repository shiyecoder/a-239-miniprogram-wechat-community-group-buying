// 核销验证页
const app = getApp()

Page({
  data: {
    pickupCode: '',
    verifyResult: null,
    verifyHistory: []
  },

  onLoad() {
    this.loadHistory()
  },

  // 输入提货码
  onCodeInput(e) {
    this.setData({ pickupCode: e.detail.value })
  },

  async verifyCode() {
    if (!this.data.pickupCode) return
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    wx.showLoading({ title: '核销中...' })
    try {
      const res = await app.request({
        url: '/order/verify',
        method: 'POST',
        data: { pickupCode: this.data.pickupCode, leaderId: userInfo.id }
      })
      wx.hideLoading()
      this.setData({
        verifyResult: { success: true, message: '核销成功！', order: res.data },
        pickupCode: ''
      })
      this.addHistory(res.data)
    } catch (e) {
      wx.hideLoading()
      this.setData({
        verifyResult: { success: false, message: e.msg || '核销失败，请检查提货码' }
      })
    }
  },

  // 添加核销记录
  addHistory(order) {
    const history = this.data.verifyHistory
    const now = new Date()
    const time = `${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}`
    history.unshift({
      id: order.id,
      goodsName: order.goodsName || '商品',
      totalAmount: order.totalAmount,
      time: time
    })
    this.setData({ verifyHistory: history })
    // 保存到本地
    wx.setStorageSync('verifyHistory_' + this.getDateStr(), history)
  },

  // 加载历史记录
  loadHistory() {
    const history = wx.getStorageSync('verifyHistory_' + this.getDateStr()) || []
    this.setData({ verifyHistory: history })
  },

  // 获取日期字符串
  getDateStr() {
    const now = new Date()
    return `${now.getFullYear()}-${(now.getMonth() + 1).toString().padStart(2, '0')}-${now.getDate().toString().padStart(2, '0')}`
  }
})
