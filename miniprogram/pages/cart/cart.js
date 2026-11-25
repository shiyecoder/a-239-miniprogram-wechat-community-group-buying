// pages/cart/cart.js
const app = getApp()
Page({
  data: { baseUrl: '', cartList: [], allSelected: true, totalPrice: '0.00', selectedCount: 0, isLeader: false },
  onShow() {
    const user = wx.getStorageSync('user')
    const isLeader = user && (user.roleName === '团长' || user.userType === 2)
    this.setData({ baseUrl: app.globalData.uploadUrl, isLeader })
    if (!isLeader) this.loadCart()
  },
  loadCart() {
    let cart = wx.getStorageSync('cart') || []
    cart = cart.map(item => ({ ...item, selected: item.selected !== false }))
    this.setData({ cartList: cart })
    this.calcTotal()
  },
  calcTotal() {
    const { cartList } = this.data
    let total = 0, count = 0, allSelected = true
    cartList.forEach(item => {
      if (item.selected) {
        total += item.groupPrice * item.quantity
        count += item.quantity
      } else {
        allSelected = false
      }
    })
    if (cartList.length === 0) allSelected = false
    this.setData({ totalPrice: total.toFixed(2), selectedCount: count, allSelected })
  },
  toggleSelect(e) {
    const idx = e.currentTarget.dataset.index
    const key = `cartList[${idx}].selected`
    this.setData({ [key]: !this.data.cartList[idx].selected })
    this.saveCart()
    this.calcTotal()
  },
  toggleAll() {
    const val = !this.data.allSelected
    const cartList = this.data.cartList.map(item => ({ ...item, selected: val }))
    this.setData({ cartList, allSelected: val })
    this.saveCart()
    this.calcTotal()
  },
  changeQty(e) {
    const { index, type } = e.currentTarget.dataset
    const key = `cartList[${index}].quantity`
    let qty = this.data.cartList[index].quantity
    if (type === 'plus') qty++
    else if (type === 'minus' && qty > 1) qty--
    this.setData({ [key]: qty })
    this.saveCart()
    this.calcTotal()
  },
  removeItem(e) {
    const idx = e.currentTarget.dataset.index
    const cartList = this.data.cartList.filter((_, i) => i !== idx)
    this.setData({ cartList })
    this.saveCart()
    this.calcTotal()
  },
  saveCart() {
    wx.setStorageSync('cart', this.data.cartList)
  },
  settle() {
    if (!app.checkLogin()) return
    const selected = this.data.cartList.filter(item => item.selected)
    if (selected.length === 0) {
      return wx.showToast({ title: '请选择商品', icon: 'none' })
    }
    // 存储选中商品信息到缓存
    wx.setStorageSync('orderGoods', selected)
    wx.navigateTo({ url: '/pages/order/confirm?fromCart=1' })
  },
  goShopping() { wx.switchTab({ url: '/pages/index/index' }) },
  goLeaderCenter() { wx.navigateTo({ url: '/pages/leader/index' }) }
})
