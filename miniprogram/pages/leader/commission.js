// 佣金明细页
const app = getApp()

Page({
  data: {
    commissionList: [],
    totalCommission: '0.00',
    monthCommission: '0.00'
  },

  onShow() {
    this.loadCommission()
  },

  async loadCommission() {
    const userInfo = wx.getStorageSync('user')
    if (!userInfo) return
    try {
      const res = await app.request({ url: '/commission/list/' + userInfo.id, data: { pageNum: 1, pageSize: 999 } })
      const list = res.data.list || res.data || []
      let total = 0
      let monthTotal = 0
      const now = new Date()
      const currentMonth = now.getMonth()
      const currentYear = now.getFullYear()
      list.forEach(item => {
        total += (item.amount || 0)
        if (item.createTime) {
          const date = new Date(item.createTime)
          if (date.getFullYear() === currentYear && date.getMonth() === currentMonth) {
            monthTotal += (item.amount || 0)
          }
        }
      })
      this.setData({
        commissionList: list,
        totalCommission: total.toFixed(2),
        monthCommission: monthTotal.toFixed(2)
      })
    } catch (e) { console.error(e) }
  }
})
