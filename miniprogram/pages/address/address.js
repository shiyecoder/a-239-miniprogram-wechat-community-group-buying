const app = getApp()

// 保定市莲池区中心坐标
const DEFAULT_LAT = 38.8743
const DEFAULT_LNG = 115.4646

Page({
  data: {
    list: [],
    showForm: false,
    editId: null,
    mapLat: DEFAULT_LAT,
    mapLng: DEFAULT_LNG,
    mapAddress: '',
    markers: [{
      id: 1,
      latitude: DEFAULT_LAT,
      longitude: DEFAULT_LNG,
      width: 28,
      height: 36
    }],
    form: {
      name: '',
      phone: '',
      province: '河北省',
      city: '保定市',
      district: '莲池区',
      detail: '',
      isDefault: false
    }
  },

  onShow() {
    this.loadList()
  },

  loadList() {
    const addresses = wx.getStorageSync('addresses') || []
    this.setData({ list: addresses })
  },

  showAddForm() {
    const user = wx.getStorageSync('user') || {}
    this.setData({
      showForm: true,
      editId: null,
      mapLat: DEFAULT_LAT,
      mapLng: DEFAULT_LNG,
      mapAddress: '河北省保定市莲池区',
      markers: [{ id: 1, latitude: DEFAULT_LAT, longitude: DEFAULT_LNG, width: 28, height: 36 }],
      form: { name: user.nickname || '', phone: user.phone || '', province: '河北省', city: '保定市', district: '莲池区', detail: '', isDefault: false }
    })
  },

  editAddress(e) {
    const item = e.currentTarget.dataset.item
    const lat = item.latitude || DEFAULT_LAT
    const lng = item.longitude || DEFAULT_LNG
    this.setData({
      showForm: true,
      editId: item.id,
      mapLat: lat,
      mapLng: lng,
      mapAddress: (item.province || '') + (item.city || '') + (item.district || '') + (item.detail || ''),
      markers: [{ id: 1, latitude: lat, longitude: lng, width: 28, height: 36 }],
      form: { ...item }
    })
  },

  hideForm() {
    this.setData({ showForm: false })
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`form.${field}`]: e.detail.value })
  },

  openMap() {
    wx.chooseLocation({
      latitude: this.data.mapLat,
      longitude: this.data.mapLng,
      success: (res) => {
        if (!res.name && !res.address) return
        const parsed = this.parseAddress(res.address || '')
        this.setData({
          mapLat: res.latitude,
          mapLng: res.longitude,
          mapAddress: res.address || res.name,
          markers: [{ id: 1, latitude: res.latitude, longitude: res.longitude, width: 28, height: 36 }],
          'form.province': parsed.province || this.data.form.province,
          'form.city': parsed.city || this.data.form.city,
          'form.district': parsed.district || this.data.form.district,
          'form.detail': res.name || this.data.form.detail,
          'form.latitude': res.latitude,
          'form.longitude': res.longitude
        })
      },
      fail: (err) => {
        if (err.errMsg && err.errMsg.indexOf('cancel') === -1) {
          wx.showToast({ title: '请在设置中开启定位权限', icon: 'none' })
        }
      }
    })
  },

  parseAddress(address) {
    const result = { province: '', city: '', district: '' }
    if (!address) return result
    const pMatch = address.match(/^(.+?省|.+?自治区|.+?市)/)
    if (pMatch) {
      result.province = pMatch[1]
      address = address.substring(pMatch[1].length)
    }
    const cMatch = address.match(/^(.+?市|.+?地区|.+?自治州)/)
    if (cMatch) {
      result.city = cMatch[1]
      address = address.substring(cMatch[1].length)
    }
    const dMatch = address.match(/^(.+?区|.+?县|.+?市)/)
    if (dMatch) {
      result.district = dMatch[1]
    }
    return result
  },

  saveAddress() {
    const { form, editId } = this.data
    if (!form.name || !form.phone || !form.detail) {
      wx.showToast({ title: '请填写完整信息', icon: 'none' })
      return
    }
    if (!/^1\d{10}$/.test(form.phone)) {
      wx.showToast({ title: '手机号格式不正确', icon: 'none' })
      return
    }

    let addresses = wx.getStorageSync('addresses') || []

    if (editId) {
      addresses = addresses.map(item =>
        item.id === editId ? { ...form, id: editId } : item
      )
    } else {
      form.id = Date.now()
      if (addresses.length === 0) {
        form.isDefault = true
      }
      addresses.push(form)
    }

    wx.setStorageSync('addresses', addresses)
    wx.showToast({ title: '保存成功', icon: 'success' })
    this.setData({ showForm: false })
    this.loadList()
  },

  deleteAddress(e) {
    const id = e.currentTarget.dataset.id
    wx.showModal({
      title: '提示',
      content: '确定删除该地址吗？',
      success: (res) => {
        if (res.confirm) {
          let addresses = wx.getStorageSync('addresses') || []
          addresses = addresses.filter(item => item.id !== id)
          wx.setStorageSync('addresses', addresses)
          wx.showToast({ title: '已删除', icon: 'success' })
          this.loadList()
        }
      }
    })
  },

  setDefault(e) {
    const id = e.currentTarget.dataset.id
    let addresses = wx.getStorageSync('addresses') || []
    addresses = addresses.map(item => ({
      ...item,
      isDefault: item.id === id
    }))
    wx.setStorageSync('addresses', addresses)
    this.loadList()
  },

  selectAddress(e) {
    const pages = getCurrentPages()
    if (pages.length > 1) {
      const prevPage = pages[pages.length - 2]
      if (prevPage.setAddress) {
        prevPage.setAddress(e.currentTarget.dataset.item)
        wx.navigateBack()
      }
    }
  }
})
