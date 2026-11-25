// 订单列表页
const app = getApp()

Page({
  data: {
    currentTab: -1,         // -1=全部, 0=待付款, 1=待发货, 2=待收货, 3=已完成
    orderList: [],
    pageNum: 1,
    pageSize: 10,
    loading: false,
    noMore: false,
    statusText: {
      0: '待付款',
      1: '待发货',
      2: '待收货',
      3: '已完成',
      4: '已取消',
      5: '退款中',
      6: '待成团'
    },
    showRefund: false,
    refundReason: '',
    refundOrder: null
  },

  onLoad(options) {
    if (options.tab) {
      this.setData({ currentTab: parseInt(options.tab) })
    }
  },

  onShow() {
    this.resetAndLoad()
  },

  // 切换状态标签
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ currentTab: tab })
    this.resetAndLoad()
  },

  // 重置并加载
  resetAndLoad() {
    this.setData({
      orderList: [],
      pageNum: 1,
      noMore: false
    })
    this.loadOrders()
  },

  async loadOrders() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    this.setData({ loading: true })
    try {
      const params = {
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize,
        userId: userInfo.id
      }
      if (this.data.currentTab >= 0) {
        params.status = this.data.currentTab
      }
      const res = await app.request({
        url: '/order/list',
        data: params
      })
      const uploadUrl = app.globalData.uploadUrl || ''
      const newList = (res.data.list || []).map(item => {
        if (item.goodsImage && item.goodsImage.startsWith('/upload')) {
          item.goodsImage = uploadUrl + item.goodsImage
        }
        return item
      })
      const total = res.data.total || 0
      this.setData({
        orderList: this.data.orderList.concat(newList),
        noMore: this.data.orderList.length + newList.length >= total,
        loading: false
      })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  // 加载更多
  loadMore() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ pageNum: this.data.pageNum + 1 })
    this.loadOrders()
  },

  // 跳转订单详情
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id })
  },

  payOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id + '&fromCreate=1' })
  },

  // 取消订单
  cancelOrder(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '取消确认',
      content: '确定要取消该订单吗？',
      success: (res) => {
        if (res.confirm) {
          this.updateOrderStatus(id, 4, '已取消')
        }
      }
    })
  },




  applyRefund(e) {
    const id = e.currentTarget.dataset.id
    var order = null
    for (var i = 0; i < this.data.orderList.length; i++) {
      if (this.data.orderList[i].id === id) {
        order = this.data.orderList[i]
        break
      }
    }
    this.setData({ showRefund: true, refundReason: '', refundOrder: order || { id: id, totalAmount: '0' } })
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
      var order = this.data.refundOrder
      await app.request({
        url: '/aftersale/add',
        method: 'POST',
        data: {
          orderId: order.id,
          orderNo: order.orderNo || '',
          userId: wx.getStorageSync('user').id,
          type: 1,
          reason: this.data.refundReason,
          amount: order.totalAmount
        }
      })
      await app.request({
        url: '/order/updateStatus/' + order.id + '?status=5',
        method: 'PUT'
      })
      this.setData({ showRefund: false })
      wx.showToast({ title: '退款申请已提交', icon: 'success' })
      this.resetAndLoad()
    } catch (e) {
      wx.showToast({ title: '提交失败', icon: 'none' })
    }
  },

  async updateOrderStatus(id, status, msg) {
    try {
      await app.request({
        url: '/order/updateStatus/' + id + '?status=' + status,
        method: 'PUT'
      })
      wx.showToast({ title: msg, icon: 'success' })
      this.resetAndLoad()
    } catch (e) {
      wx.showToast({ title: '操作失败', icon: 'none' })
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.resetAndLoad()
    wx.stopPullDownRefresh()
  }
})
