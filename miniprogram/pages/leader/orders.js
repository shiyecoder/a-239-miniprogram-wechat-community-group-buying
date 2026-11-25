// 团长订单管理页
const app = getApp()

Page({
  data: {
    currentTab: -1,
    orderList: [],
    pageNum: 1,
    pageSize: 10,
    loading: false,
    noMore: false,
    statusText: { 0: '待付款', 1: '待发货', 2: '待自提', 3: '已完成', 4: '已取消', 5: '退款中', 6: '待成团' }
  },

  onLoad() {
    this.loadOrders()
  },

  onShow() {
    this.resetAndLoad()
  },

  switchTab(e) {
    this.setData({ currentTab: e.currentTarget.dataset.tab })
    this.resetAndLoad()
  },

  resetAndLoad() {
    this.setData({ orderList: [], pageNum: 1, noMore: false })
    this.loadOrders()
  },

  async loadOrders() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    this.setData({ loading: true })
    try {
      const reqData = {
        pageNum: this.data.pageNum,
        pageSize: this.data.pageSize,
        leaderId: userInfo.id
      }
      if (this.data.currentTab >= 0) {
        reqData.status = this.data.currentTab
      }
      const res = await app.request({ url: '/order/list', data: reqData })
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

  loadMore() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ pageNum: this.data.pageNum + 1 })
    this.loadOrders()
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id })
  },

  onPullDownRefresh() {
    this.resetAndLoad()
    wx.stopPullDownRefresh()
  }
})
