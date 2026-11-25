const app = getApp()

Page({
  data: {
    groupId: null,
    goodsId: null,
    group: {},
    goods: {},
    baseUrl: '',
    countdown: '',
    progress: 0,
    remaining: 0,
    isExpired: false,
    alreadyJoined: false
  },

  _timer: null,

  onLoad(options) {
    this.setData({
      baseUrl: app.globalData.uploadUrl,
      groupId: options.groupId,
      goodsId: options.goodsId
    })
    this.loadData()
  },

  onUnload() {
    if (this._timer) clearInterval(this._timer)
  },

  async loadData() {
    try {
      if (this.data.groupId) {
        var res = await app.request({ url: '/group/' + this.data.groupId })
        var group = res.data || {}
        var progress = group.requiredNum ? Math.round(group.currentNum / group.requiredNum * 100) : 0
        var remaining = group.requiredNum - group.currentNum
        this.setData({ group: group, progress: progress, remaining: remaining })
        if (group.status === 0) {
          this.startCountdown(group.expireTime)
        } else if (group.status === 1) {
          this.setData({ countdown: '已成团' })
        } else {
          this.setData({ countdown: '已结束', isExpired: true })
        }
      }
      if (this.data.goodsId) {
        var res2 = await app.request({ url: '/goods/' + this.data.goodsId })
        this.setData({ goods: res2.data || {} })
      }
      this.checkJoined()
    } catch (e) { console.error(e) }
  },

  startCountdown(expireTimeStr) {
    if (this._timer) clearInterval(this._timer)
    var expireTime = new Date(expireTimeStr.replace(/-/g, '/')).getTime()
    var self = this
    var tick = function() {
      var now = Date.now()
      var diff = expireTime - now
      if (diff <= 0) {
        clearInterval(self._timer)
        self.setData({ countdown: '已过期', isExpired: true })
        return
      }
      var hours = Math.floor(diff / 3600000)
      var minutes = Math.floor((diff % 3600000) / 60000)
      var seconds = Math.floor((diff % 60000) / 1000)
      var h = hours < 10 ? '0' + hours : '' + hours
      var m = minutes < 10 ? '0' + minutes : '' + minutes
      var s = seconds < 10 ? '0' + seconds : '' + seconds
      self.setData({ countdown: h + ':' + m + ':' + s })
    }
    tick()
    this._timer = setInterval(tick, 1000)
  },

  async checkJoined() {
    var user = wx.getStorageSync('user')
    if (!user || !this.data.groupId) return
    try {
      var res = await app.request({
        url: '/order/list',
        data: { userId: user.id, pageNum: 1, pageSize: 100 }
      })
      var orders = res.data.list || []
      var groupId = parseInt(this.data.groupId)
      var joined = false
      for (var i = 0; i < orders.length; i++) {
        if (orders[i].groupId === groupId && orders[i].status !== 4) {
          joined = true
          break
        }
      }
      this.setData({ alreadyJoined: joined })
    } catch (e) { console.error(e) }
  },

  joinThisGroup() {
    if (!app.checkLogin()) return
    var goods = this.data.goods
    var orderGoods = [{}]
    for (var k in goods) { orderGoods[0][k] = goods[k] }
    orderGoods[0].quantity = 1
    wx.setStorageSync('orderGoods', orderGoods)
    wx.setStorageSync('groupMode', 'join')
    wx.setStorageSync('joinGroupId', this.data.groupId)
    wx.navigateTo({ url: '/pages/order/confirm' })
  },

  goGoodsDetail() {
    wx.navigateBack()
  }
})
