const app = getApp()

Page({
  data: {
    userInfo: {},
    roleText: '',
    avatarUrl: '/images/default-avatar.png',
    profileForm: { nickname: '', phone: '', email: '' },
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  },

  onLoad() {
    this.loadUser()
  },

  loadUser() {
    const user = wx.getStorageSync('user')
    if (!user) return
    const roleMap = { '普通用户': '普通用户', '团长': '团长' }
    let avatarUrl = '/images/default-avatar.png'
    if (user.avatar) {
      avatarUrl = user.avatar.startsWith('http') ? user.avatar : app.globalData.uploadUrl + user.avatar
    }
    this.setData({
      userInfo: user,
      roleText: roleMap[user.role] || user.role || '普通用户',
      avatarUrl,
      profileForm: {
        nickname: user.nickname || '',
        phone: user.phone || '',
        email: user.email || ''
      }
    })
  },

  chooseAvatar() {
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: (res) => {
        const tempFilePath = res.tempFiles[0].tempFilePath
        this.uploadAvatar(tempFilePath)
      }
    })
  },

  uploadAvatar(filePath) {
    const baseUrl = app.globalData.baseUrl
    wx.showLoading({ title: '上传中...' })
    wx.uploadFile({
      url: baseUrl + '/file/upload',
      filePath,
      name: 'file',
      success: (res) => {
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          const avatarPath = data.data
          const userInfo = this.data.userInfo
          userInfo.avatar = avatarPath
          app.request({
            url: '/user/update',
            method: 'PUT',
            data: { id: userInfo.id, avatar: avatarPath }
          }).then(() => {
            wx.setStorageSync('user', userInfo)
            const avatarUrl = avatarPath.startsWith('http') ? avatarPath : app.globalData.uploadUrl + avatarPath
            this.setData({ userInfo, avatarUrl })
            wx.showToast({ title: '头像更新成功', icon: 'success' })
          }).catch(() => {
            wx.showToast({ title: '保存失败', icon: 'none' })
          })
        } else {
          wx.showToast({ title: data.msg || '上传失败', icon: 'none' })
        }
      },
      fail: () => {
        wx.showToast({ title: '上传失败', icon: 'none' })
      },
      complete: () => {
        wx.hideLoading()
      }
    })
  },

  onProfileInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [`profileForm.${field}`]: e.detail.value })
  },

  async saveProfile() {
    const { profileForm, userInfo } = this.data
    if (!profileForm.nickname) {
      wx.showToast({ title: '请输入姓名', icon: 'none' })
      return
    }
    try {
      await app.request({
        url: '/user/update',
        method: 'PUT',
        data: { id: userInfo.id, ...profileForm }
      })
      const updated = { ...userInfo, ...profileForm }
      wx.setStorageSync('user', updated)
      this.setData({ userInfo: updated })
      wx.showToast({ title: '保存成功', icon: 'success' })
    } catch (e) {
      wx.showToast({ title: '保存失败', icon: 'none' })
    }
  },

  onPwdInput(e) {
    const field = e.currentTarget.dataset.field
    this.setData({ [field]: e.detail.value })
  },

  async submitPassword() {
    const { oldPassword, newPassword, confirmPassword, userInfo } = this.data
    if (!oldPassword || !newPassword) {
      wx.showToast({ title: '请填写完整', icon: 'none' })
      return
    }
    if (newPassword.length < 6) {
      wx.showToast({ title: '密码至少6位', icon: 'none' })
      return
    }
    if (newPassword !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }
    try {
      await app.request({
        url: '/auth/updatePassword',
        method: 'POST',
        data: { userId: String(userInfo.id), oldPassword, newPassword }
      })
      wx.showToast({ title: '修改成功，请重新登录', icon: 'none', duration: 2000 })
      setTimeout(() => {
        wx.removeStorageSync('user')
        wx.removeStorageSync('menus')
        wx.reLaunch({ url: '/pages/login/login' })
      }, 2000)
    } catch (e) {
      wx.showToast({ title: '修改失败', icon: 'none' })
    }
  }
})
