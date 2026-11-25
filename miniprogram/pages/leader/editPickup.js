const app = getApp()

Page({
  data: {
    leaderInfo: {},
    form: { communityName: '', communityAddress: '', pickupAddress: '', phone: '' }
  },

  onLoad() {
    this.loadLeaderInfo()
  },

  async loadLeaderInfo() {
    const user = wx.getStorageSync('user')
    if (!user) return
    try {
      const res = await app.request({ url: '/leader/user/' + user.id })
      if (res.data) {
        const info = res.data
        this.setData({
          leaderInfo: info,
          form: {
            communityName: info.communityName || '',
            communityAddress: info.communityAddress || '',
            pickupAddress: info.pickupAddress || '',
            phone: info.phone || ''
          }
        })
      }
    } catch (e) { console.error(e) }
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ ['form.' + field]: e.detail.value })
  },

  chooseAddress() {
    wx.chooseLocation({
      latitude: 38.87,
      longitude: 115.47,
      success: (res) => {
        if (res.address) {
          this.setData({
            'form.pickupAddress': res.address + (res.name ? '(' + res.name + ')' : '')
          })
        }
      }
    })
  },

  chooseCommunityAddress() {
    wx.chooseLocation({
      latitude: 38.87,
      longitude: 115.47,
      success: (res) => {
        if (res.address) {
          this.setData({
            'form.communityAddress': res.address + (res.name ? '(' + res.name + ')' : '')
          })
        }
      }
    })
  },

  async save() {
    const { form, leaderInfo } = this.data
    if (!form.communityName) return wx.showToast({ title: '请填写社区名称', icon: 'none' })
    if (!form.communityAddress) return wx.showToast({ title: '请填写小区地址', icon: 'none' })
    if (!form.pickupAddress) return wx.showToast({ title: '请填写提货地址', icon: 'none' })
    if (!form.phone) return wx.showToast({ title: '请填写联系电话', icon: 'none' })
    try {
      await app.request({
        url: '/leader/update',
        method: 'PUT',
        data: { id: leaderInfo.id, ...form }
      })
      wx.showToast({ title: '保存成功', icon: 'success' })
      setTimeout(() => wx.navigateBack(), 800)
    } catch (e) { console.error(e) }
  }
})
