// pages/index/index.js
const app = getApp()

Page({
  data: {
    baseUrl: '',
    keyword: '',
    banners: [],
    notices: [],
    categories: [],
    goodsList: [],
    pageNum: 1,
    pageSize: 4,
    loading: false,
    noMore: false,
    categoryIcons: ['🍎', '🥬', '🥩', '🐟', '🍞', '🥛', '🍿', '🧊', '🏠', '🎁'],
    showNoticeDetail: false,
    currentNotice: {},
    noticeIndex: 0,
    isLeader: false,
    leaderOrders: { toShip: 0, toPickup: 0, refunding: 0, todayCompleted: 0, total: 0 },
    leaderRecentOrders: []
  },

  onLoad() {
    this.setData({ baseUrl: app.globalData.uploadUrl })
    this.loadBanners()
    this.loadNotices()
    this.checkRole()
  },

  onShow() {
    this.checkRole()
  },

  checkRole() {
    const user = wx.getStorageSync('user')
    const isLeader = user && (user.roleName === '团长' || user.userType === 2)
    this.setData({ isLeader })
    if (isLeader) {
      this.loadLeaderDashboard()
    } else {
      this.loadCategories()
      this.loadGoods()
    }
  },

  async loadLeaderDashboard() {
    const user = wx.getStorageSync('user')
    if (!user) return
    const statusArr = [{ status: 1, key: 'toShip' }, { status: 2, key: 'toPickup' }, { status: 5, key: 'refunding' }]
    for (var i = 0; i < statusArr.length; i++) {
      try {
        var res = await app.request({
          url: '/order/list',
          data: { pageNum: 1, pageSize: 1, leaderId: user.id, status: statusArr[i].status }
        })
        this.setData({ ['leaderOrders.' + statusArr[i].key]: res.data.total || 0 })
      } catch (e) { console.error(e) }
    }
    try {
      const res = await app.request({
        url: '/order/list',
        data: { pageNum: 1, pageSize: 999, leaderId: user.id }
      })
      const total = res.data.total || 0
      const orders = res.data.list || []
      const today = new Date()
      const todayStr = today.getFullYear() + '-' +
        String(today.getMonth() + 1).padStart(2, '0') + '-' +
        String(today.getDate()).padStart(2, '0')
      let todayCompleted = 0
      orders.forEach(o => {
        if (o.status === 3 && o.completeTime && o.completeTime.startsWith(todayStr)) todayCompleted++
      })
      this.setData({
        'leaderOrders.total': total,
        'leaderOrders.todayCompleted': todayCompleted
      })
    } catch (e) { console.error(e) }
    try {
      const statusText = { 0: '待付款', 1: '待发货', 2: '待自提', 3: '已完成', 4: '已取消', 5: '退款中', 6: '待成团' }
      const res = await app.request({
        url: '/order/list',
        data: { pageNum: 1, pageSize: 5, leaderId: user.id }
      })
      const list = (res.data.list || []).map(o => ({
        ...o,
        statusText: statusText[o.status] || '未知'
      }))
      this.setData({ leaderRecentOrders: list })
    } catch (e) { console.error(e) }
  },

  onPullDownRefresh() {
    if (this.data.isLeader) {
      this.loadLeaderDashboard()
    } else {
      this.setData({ pageNum: 1, goodsList: [], noMore: false })
      this.loadGoods()
    }
    this.loadBanners()
    wx.stopPullDownRefresh()
  },

  onReachBottom() {},

  onSearchInput(e) {
    this.setData({ keyword: e.detail.value })
  },

  onSearch() {
    this.setData({ pageNum: 1, goodsList: [], noMore: false })
    this.loadGoods()
  },

  // 加载轮播广告
  async loadBanners() {
    try {
      const res = await app.request({ url: '/ad/active' })
      this.setData({ banners: res.data || [] })
    } catch (e) { console.error(e) }
  },

  // 加载公告
  async loadNotices() {
    try {
      const res = await app.request({ url: '/notice/active' })
      this.setData({ notices: res.data || [] })
    } catch (e) { console.error(e) }
  },

  // 加载分类
  async loadCategories() {
    try {
      const res = await app.request({ url: '/category/all' })
      this.setData({ categories: (res.data || []).slice(0, 8) })
    } catch (e) { console.error(e) }
  },

  // 加载商品列表
  async loadGoods() {
    if (this.data.loading || this.data.noMore) return
    this.setData({ loading: true })
    try {
      const res = await app.request({
        url: '/goods/list',
        data: {
          goodsName: this.data.keyword,
          status: 1,
          pageNum: this.data.pageNum,
          pageSize: this.data.pageSize
        }
      })
      const list = res.data.list || []
      const newList = this.data.pageNum === 1 ? list : this.data.goodsList.concat(list)
      this.setData({
        goodsList: newList,
        pageNum: this.data.pageNum + 1,
        noMore: list.length < this.data.pageSize
      })
    } catch (e) { console.error(e) }
    finally { this.setData({ loading: false }) }
  },

  onNoticeChange(e) {
    this.setData({ noticeIndex: e.detail.current })
  },

  showNotice() {
    const notice = this.data.notices[this.data.noticeIndex]
    if (!notice) return
    this.setData({ showNoticeDetail: true, currentNotice: notice })
  },

  closeNotice() {
    this.setData({ showNoticeDetail: false })
  },

  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/goods/detail?id=${id}` })
  },

  goCategory(e) {
    const { id, name } = e.currentTarget.dataset
    app.globalData.selectedCategoryId = id
    wx.switchTab({ url: '/pages/category/category' })
  },

  goMore() {
    wx.switchTab({ url: '/pages/category/category' })
  },

  goLeaderPage(e) {
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },

  goLeaderOrderDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/order/detail?id=' + id })
  }
})
