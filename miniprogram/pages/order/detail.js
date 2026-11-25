const app = getApp()

Page({
  data: {
    orderId: null,
    order: {},
    fromCreate: false,
    countdown: '',
    statusText: { 0: '待付款', 1: '待发货', 2: '待收货', 3: '已完成', 4: '已取消', 5: '退款中', 6: '待成团' },
    statusIcon: { 0: '💰', 1: '📦', 2: '🚚', 3: '✅', 4: '❌', 5: '↩️', 6: '👥' },
    statusDesc: {
      0: '请尽快完成支付',
      1: '商家正在处理您的订单',
      2: '商品已到达自提点，请凭提货码前往团长处取货',
      3: '订单已完成，感谢您的购买',
      4: '订单已取消',
      5: '退款申请处理中',
      6: '正在等待其他用户参团，成团后自动发货'
    },
    showPay: false,
    payMethod: 'wechat',
    showPassword: false,
    pwdLength: 0,
    pwdValue: '',
    showResult: false,
    groupInfo: null,
    showRefund: false,
    refundReason: ''
  },

  _countdownTimer: null,

  onLoad(options) {
    if (options.id) {
      this.setData({ orderId: options.id })
      if (options.fromCreate === '1') {
        this.setData({ fromCreate: true })
      }
      this.loadOrder()
    }
  },

  onShow() {
    if (this.data.orderId && !this.data.fromCreate) {
      this.loadOrder()
    }
  },

  onUnload() {
    if (this._countdownTimer) clearInterval(this._countdownTimer)
  },

  async loadOrder() {
    try {
      const res = await app.request({ url: '/order/' + this.data.orderId })
      const order = res.data || {}
      if (order.goodsImage && order.goodsImage.startsWith('/upload')) {
        order.goodsImage = app.globalData.uploadUrl + order.goodsImage
      }
      this.setData({ order })
      if (res.data && res.data.status === 0) {
        this.startCountdown()
      }
      if (res.data && res.data.status === 6 && res.data.groupId) {
        this.loadGroupInfo(res.data.groupId)
      }
      if (this.data.fromCreate && res.data && res.data.status === 0) {
        this.setData({ fromCreate: false })
        setTimeout(() => this.showPayPanel(), 600)
      }
    } catch (e) { console.error(e) }
  },

  async loadGroupInfo(groupId) {
    try {
      const res = await app.request({ url: '/group/' + groupId })
      if (res.data) {
        this.setData({ groupInfo: res.data })
      }
    } catch (e) { console.error(e) }
  },

  startCountdown() {
    if (this._countdownTimer) clearInterval(this._countdownTimer)
    let remaining = 30 * 60
    const tick = () => {
      if (remaining <= 0) {
        clearInterval(this._countdownTimer)
        this.setData({ countdown: '已超时' })
        return
      }
      const min = Math.floor(remaining / 60)
      const sec = remaining % 60
      this.setData({ countdown: (min < 10 ? '0' : '') + min + ':' + (sec < 10 ? '0' : '') + sec })
      remaining--
    }
    tick()
    this._countdownTimer = setInterval(tick, 1000)
  },

  // ===== 支付流程 =====
  showPayPanel() {
    this.setData({ showPay: true, payMethod: 'wechat' })
  },

  closePayPanel() {
    this.setData({ showPay: false })
  },

  stopBubble() {},

  selectPayMethod(e) {
    this.setData({ payMethod: e.currentTarget.dataset.method })
  },

  confirmPay() {
    this.setData({ showPay: false, showPassword: true, pwdLength: 0, pwdValue: '' })
  },

  cancelPassword() {
    this.setData({ showPassword: false, pwdLength: 0, pwdValue: '' })
  },

  onKeyTap(e) {
    if (this.data.pwdLength >= 6) return
    const key = e.currentTarget.dataset.key
    const newVal = this.data.pwdValue + key
    this.setData({ pwdValue: newVal, pwdLength: newVal.length })
    if (newVal.length === 6) {
      setTimeout(() => this.processPayment(), 300)
    }
  },

  onKeyDelete() {
    if (this.data.pwdLength <= 0) return
    const newVal = this.data.pwdValue.slice(0, -1)
    this.setData({ pwdValue: newVal, pwdLength: newVal.length })
  },

  async processPayment() {
    this.setData({ showPassword: false })
    wx.showLoading({ title: '支付处理中...' })
    try {
      await app.request({
        url: '/order/pay/' + this.data.orderId,
        method: 'PUT'
      })
      wx.hideLoading()
      if (this._countdownTimer) clearInterval(this._countdownTimer)
      this.setData({ showResult: true, countdown: '' })
      this.loadOrder()
    } catch (e) {
      wx.hideLoading()
      wx.showToast({ title: '支付失败，请重试', icon: 'none' })
    }
  },

  closeResult() {
    this.setData({ showResult: false })
  },

  // ===== 其他操作 =====
  cancelOrder() {
    wx.showModal({
      title: '取消确认',
      content: '确定取消该订单吗？取消后无法恢复',
      confirmColor: '#e64340',
      success: (res) => {
        if (res.confirm) this.updateStatus(4, '已取消')
      }
    })
  },




  applyRefund() {
    this.setData({ showRefund: true, refundReason: '' })
  },

  onRefundInput(e) {
    this.setData({ refundReason: e.detail.value })
  },

  closeRefund() {
    this.setData({ showRefund: false })
  },

  async submitRefund() {
    if (!this.data.refundReason.trim()) {
      return wx.showToast({ title: '请输入退款原因', icon: 'none' })
    }
    try {
      var order = this.data.order
      await app.request({
        url: '/aftersale/add',
        method: 'POST',
        data: {
          orderId: order.id,
          orderNo: order.orderNo,
          userId: wx.getStorageSync('user').id,
          type: 1,
          reason: this.data.refundReason,
          amount: order.totalAmount
        }
      })
      await app.request({
        url: '/order/updateStatus/' + this.data.orderId + '?status=5',
        method: 'PUT'
      })
      this.setData({ showRefund: false })
      wx.showToast({ title: '退款申请已提交', icon: 'success' })
      this.loadOrder()
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  },

  async updateStatus(status, msg) {
    try {
      await app.request({
        url: '/order/updateStatus/' + this.data.orderId + '?status=' + status,
        method: 'PUT'
      })
      wx.showToast({ title: msg, icon: 'success' })
      this.loadOrder()
    } catch (e) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  }
})
