// 我的收藏页
const app = getApp()

Page({
  data: {
    list: [],
    loading: false
  },

  onShow() {
    this.loadCollection()
  },

  async loadCollection() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    this.setData({ loading: true })
    try {
      const res = await app.request({ url: '/collection/list/' + userInfo.id })
      const list = (res.data.list || res.data || []).map(item => {
        if (item.goodsImage && item.goodsImage.startsWith('/upload')) {
          item.goodsImage = app.globalData.uploadUrl + item.goodsImage
        }
        return item
      })
      this.setData({ list, loading: false })
    } catch (e) {
      this.setData({ loading: false })
    }
  },

  removeCollect(e) {
    const goodsId = e.currentTarget.dataset.goodsid
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    wx.showModal({
      title: '提示',
      content: '确定取消收藏吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: '/collection/toggle',
              method: 'POST',
              data: { userId: userInfo.id, goodsId: goodsId }
            })
            wx.showToast({ title: '已取消收藏', icon: 'success' })
            this.loadCollection()
          } catch (e) { console.error(e) }
        }
      }
    })
  },

  // 跳转商品详情
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: '/pages/goods/detail?id=' + id })
  },

  // 去首页
  goHome() {
    wx.switchTab({ url: '/pages/index/index' })
  }
})
