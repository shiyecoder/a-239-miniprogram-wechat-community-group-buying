const app = getApp()
Page({
  data: {
    baseUrl: '',
    goods: {},
    pickupPoints: [],
    pickupIndex: 0,
    isCollected: false,
    isLeader: false,
    groupList: [],
    isGroupGoods: false
  },

  onLoad(options) {
    const user = wx.getStorageSync('user')
    const isLeader = user && (user.roleName === '团长' || user.userType === 2)
    this.setData({ baseUrl: app.globalData.uploadUrl, isLeader })
    if (options.id) {
      this.loadGoods(options.id)
      this.loadPickupPoints()
      this.checkCollect(options.id)
      this.loadGroupList(options.id)
    }
  },

  async loadGoods(id) {
    try {
      const res = await app.request({ url: '/goods/' + id })
      const goods = res.data || {}
      const isGroupGoods = goods.groupNum > 0 && goods.groupPrice
      this.setData({ goods, isGroupGoods })
    } catch (e) { console.error(e) }
  },

  async loadGroupList(goodsId) {
    try {
      const res = await app.request({ url: '/group/active/' + goodsId })
      var list = res.data || []
      var user = wx.getStorageSync('user')
      if (user && list.length > 0) {
        var orderRes = await app.request({
          url: '/order/list',
          data: { userId: user.id, pageNum: 1, pageSize: 100, status: 6 }
        })
        var myOrders = orderRes.data.list || []
        var myGroupIds = {}
        for (var i = 0; i < myOrders.length; i++) {
          if (myOrders[i].groupId) myGroupIds[myOrders[i].groupId] = true
        }
        for (var j = 0; j < list.length; j++) {
          list[j].joined = !!myGroupIds[list[j].id]
        }
      }
      this.setData({ groupList: list })
    } catch (e) { console.error(e) }
  },

  async loadPickupPoints() {
    try {
      const res = await app.request({ url: '/leader/pickupPoints' })
      this.setData({ pickupPoints: res.data || [] })
    } catch (e) { console.error(e) }
  },

  async checkCollect(goodsId) {
    const user = wx.getStorageSync('user')
    if (!user) return
    try {
      const res = await app.request({ url: '/collection/check?userId=' + user.id + '&goodsId=' + goodsId })
      this.setData({ isCollected: res.data })
    } catch (e) { console.error(e) }
  },

  onPickupChange(e) { this.setData({ pickupIndex: e.detail.value }) },

  async toggleCollect() {
    if (!app.checkLogin()) return
    const user = wx.getStorageSync('user')
    try {
      await app.request({ url: '/collection/toggle', method: 'POST', data: { userId: user.id, goodsId: this.data.goods.id } })
      this.setData({ isCollected: !this.data.isCollected })
      wx.showToast({ title: this.data.isCollected ? '已收藏' : '取消收藏', icon: 'success' })
    } catch (e) { console.error(e) }
  },

  addToCart() {
    if (!app.checkLogin()) return
    var cart = wx.getStorageSync('cart') || []
    var goods = this.data.goods
    var existing = cart.find(function(c) { return c.id === goods.id })
    if (existing) {
      existing.quantity += 1
    } else {
      var item = {}
      for (var k in goods) { item[k] = goods[k] }
      item.quantity = 1
      cart.push(item)
    }
    wx.setStorageSync('cart', cart)
    wx.showToast({ title: '已加入购物车', icon: 'success' })
  },

  buyNow() {
    if (!app.checkLogin()) return
    var goods = this.data.goods
    var pickupPoints = this.data.pickupPoints
    var pickupIndex = this.data.pickupIndex
    if (pickupPoints.length === 0) {
      return wx.showToast({ title: '暂无可用自提点', icon: 'none' })
    }
    var orderGoods = [{}]
    for (var k in goods) { orderGoods[0][k] = goods[k] }
    orderGoods[0].quantity = 1
    wx.setStorageSync('orderGoods', orderGoods)
    wx.navigateTo({ url: '/pages/order/confirm' })
  },

  joinGroup(e) {
    if (!app.checkLogin()) return
    var groupId = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/group/detail?groupId=' + groupId + '&goodsId=' + this.data.goods.id })
  },

  startNewGroup() {
    if (!app.checkLogin()) return
    var goods = this.data.goods
    var pickupPoints = this.data.pickupPoints
    if (pickupPoints.length === 0) {
      return wx.showToast({ title: '暂无可用自提点', icon: 'none' })
    }
    var orderGoods = [{}]
    for (var k in goods) { orderGoods[0][k] = goods[k] }
    orderGoods[0].quantity = 1
    wx.setStorageSync('orderGoods', orderGoods)
    wx.setStorageSync('groupMode', 'new')
    wx.navigateTo({ url: '/pages/order/confirm' })
  },

  goGroupDetail(e) {
    var id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/group/detail?groupId=' + id + '&goodsId=' + this.data.goods.id })
  }
})
