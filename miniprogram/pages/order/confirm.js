// 订单确认页
const app = getApp()

Page({
  data: {
    goodsList: [],
    pickupPoint: null,
    pickupPoints: [],
    showPickup: false,
    remark: '',
    totalPrice: '0.00',
    totalCount: 0,
    canSubmit: false,
    groupMode: '',
    joinGroupId: null,
    baseUrl: '',
    receiverAddress: null
  },

  onLoad(options) {
    const baseUrl = app.globalData.uploadUrl || ''
    this.setData({ baseUrl: baseUrl })
    const goodsData = wx.getStorageSync('orderGoods')
    if (goodsData) {
      this.setData({ goodsList: goodsData })
      this.calcTotal()
    }
    var groupMode = wx.getStorageSync('groupMode') || ''
    var joinGroupId = wx.getStorageSync('joinGroupId') || null
    this.setData({ groupMode: groupMode, joinGroupId: joinGroupId })
    wx.removeStorageSync('groupMode')
    wx.removeStorageSync('joinGroupId')
    this.loadPickupPoints()
    this.loadDefaultAddress()
  },

  onShow() {
    // 从地址页返回时重新加载默认地址
    if (!this.data.receiverAddress) this.loadDefaultAddress()
  },

  loadDefaultAddress() {
    const list = wx.getStorageSync('addresses') || []
    if (list.length === 0) return
    const def = list.find(a => a.isDefault) || list[0]
    this.setData({ receiverAddress: def })
  },

  // 跳转地址页选择
  chooseReceiver() {
    wx.navigateTo({ url: '/pages/address/address?select=1' })
  },

  // 供地址页调用回传
  setAddress(addr) {
    if (addr) this.setData({ receiverAddress: addr })
  },

  async loadPickupPoints() {
    try {
      const res = await app.request({ url: '/leader/pickupPoints' })
      this.setData({ pickupPoints: res.data || [] })
      if (res.data && res.data.length === 1) {
        this.setData({ pickupPoint: res.data[0], canSubmit: true })
      }
    } catch (e) { console.error(e) }
  },

  // 计算总价和总数量
  calcTotal() {
    const { goodsList } = this.data
    let totalPrice = 0
    let totalCount = 0
    goodsList.forEach(item => {
      totalPrice += (item.groupPrice || item.price) * item.quantity
      totalCount += item.quantity
    })
    this.setData({
      totalPrice: totalPrice.toFixed(2),
      totalCount
    })
  },

  // 显示自提点选择
  selectPickup() {
    this.setData({ showPickup: true })
  },

  // 关闭自提点弹窗
  closePickup() {
    this.setData({ showPickup: false })
  },

  // 选择自提点
  choosePickup(e) {
    const item = e.currentTarget.dataset.item
    this.setData({
      pickupPoint: item,
      showPickup: false,
      canSubmit: true
    })
  },

  // 备注输入
  onRemarkInput(e) {
    this.setData({ remark: e.detail.value })
  },

  async submitOrder() {
    if (!this.data.canSubmit) return
    if (!this.data.pickupPoint) {
      wx.showToast({ title: '请选择自提点', icon: 'none' })
      return
    }
    if (!this.data.receiverAddress) {
      wx.showToast({ title: '请选择收货地址', icon: 'none' })
      return
    }
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => { wx.navigateTo({ url: '/pages/login/login' }) }, 1000)
      return
    }

    this.setData({ canSubmit: false })
    wx.showLoading({ title: '正在创建订单...' })

    let lastOrderId = null
    let successCount = 0
    let failCount = 0
    const addr = this.data.receiverAddress
    const fullAddr = (addr.province || '') + (addr.city || '') + (addr.district || '') + (addr.detail || '')
    for (const goods of this.data.goodsList) {
      try {
        var orderData = {
          userId: userInfo.id,
          goodsId: goods.id,
          quantity: goods.quantity,
          leaderId: this.data.pickupPoint.userId,
          remark: this.data.remark,
          pickupAddress: this.data.pickupPoint.pickupAddress,
          receiverName: addr.name,
          receiverPhone: addr.phone,
          receiverAddress: fullAddr
        }
        if (this.data.groupMode === 'join' && this.data.joinGroupId) {
          orderData.groupId = this.data.joinGroupId
        }
        const res = await app.request({
          url: '/order/create',
          method: 'POST',
          data: orderData
        })
        successCount++
        if (res.data && res.data.id) lastOrderId = res.data.id
      } catch (e) { failCount++ }
    }
    wx.hideLoading()

    if (failCount > 0) {
      this.setData({ canSubmit: true })
      wx.showToast({ title: successCount + '个成功，' + failCount + '个失败', icon: 'none' })
      return
    }

    this.clearOrderedItems()

    if (lastOrderId) {
      wx.redirectTo({ url: '/pages/order/detail?id=' + lastOrderId + '&fromCreate=1' })
    } else {
      wx.showToast({ title: '下单成功', icon: 'success' })
      setTimeout(() => { wx.redirectTo({ url: '/pages/order/list' }) }, 1500)
    }
  },

  // 清除已下单商品
  clearOrderedItems() {
    const cart = wx.getStorageSync('cart') || []
    const orderedIds = this.data.goodsList.map(g => g.id)
    const newCart = cart.filter(item => !orderedIds.includes(item.id))
    wx.setStorageSync('cart', newCart)
    wx.removeStorageSync('orderGoods')
  }
})
