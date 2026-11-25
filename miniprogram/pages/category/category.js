// pages/category/category.js
const app = getApp()
Page({
  data: { baseUrl: '', categories: [], goodsList: [], currentCate: 0, pageNum: 1 },
  onLoad() {
    this.setData({ baseUrl: app.globalData.uploadUrl })
    this.loadCategories()
  },
  onShow() {
    var selectedId = app.globalData.selectedCategoryId
    if (selectedId && this.data.categories.length > 0) {
      app.globalData.selectedCategoryId = null
      var cats = this.data.categories
      for (var i = 0; i < cats.length; i++) {
        if (cats[i].id === selectedId) {
          this.setData({ currentCate: i, goodsList: [] })
          this.loadGoods(cats[i].id)
          return
        }
      }
    }
  },
  async loadCategories() {
    try {
      const res = await app.request({ url: '/category/all' })
      const cats = res.data || []
      this.setData({ categories: cats })
      var selectedId = app.globalData.selectedCategoryId
      if (selectedId) {
        app.globalData.selectedCategoryId = null
        for (var i = 0; i < cats.length; i++) {
          if (cats[i].id === selectedId) {
            this.setData({ currentCate: i })
            this.loadGoods(cats[i].id)
            return
          }
        }
      }
      if (cats.length > 0) this.loadGoods(cats[0].id)
    } catch (e) { console.error(e) }
  },
  switchCate(e) {
    const { index, id } = e.currentTarget.dataset
    this.setData({ currentCate: index, pageNum: 1, goodsList: [] })
    this.loadGoods(id)
  },
  async loadGoods(categoryId) {
    try {
      const id = categoryId || this.data.categories[this.data.currentCate]?.id
      const res = await app.request({ url: '/goods/list', data: { categoryId: id, status: 1, pageNum: 1, pageSize: 50 } })
      this.setData({ goodsList: res.data.list || [] })
    } catch (e) { console.error(e) }
  },
  loadMore() { /* 简化处理 */ },
  goDetail(e) {
    wx.navigateTo({ url: `/pages/goods/detail?id=${e.currentTarget.dataset.id}` })
  }
})
