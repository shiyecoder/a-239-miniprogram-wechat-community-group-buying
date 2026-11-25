// pages/login/login.js
const app = getApp()

Page({
  data: {
    isRegister: false,
    loading: false,
    username: '',
    password: '',
    regUsername: '',
    regName: '',
    regPassword: '',
    roles: ['普通用户', '团长'],
    roleIndex: 0
  },

  onUsernameInput(e) { this.setData({ username: e.detail.value }) },
  onPasswordInput(e) { this.setData({ password: e.detail.value }) },
  onRegUsernameInput(e) { this.setData({ regUsername: e.detail.value }) },
  onRegNameInput(e) { this.setData({ regName: e.detail.value }) },
  onRegPasswordInput(e) { this.setData({ regPassword: e.detail.value }) },
  onRoleChange(e) { this.setData({ roleIndex: e.detail.value }) },

  toggleMode() {
    this.setData({ isRegister: !this.data.isRegister })
  },

  // 登录
  async handleLogin() {
    const { username, password } = this.data
    if (!username || !password) {
      return wx.showToast({ title: '请填写完整', icon: 'none' })
    }
    this.setData({ loading: true })
    try {
      const res = await app.request({
        url: '/auth/login',
        method: 'POST',
        data: { username, password }
      })
      const data = res.data || {}
      const user = data.user
      const menus = data.menus || []
      if (!user) {
        wx.showToast({ title: '登录数据异常', icon: 'none' })
        return
      }
      wx.setStorageSync('user', user)
      wx.setStorageSync('menus', menus)
      app.globalData.userInfo = user
      wx.showToast({ title: '登录成功', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/index/index' })
      }, 800)
    } catch (e) {
      console.error(e)
    } finally {
      this.setData({ loading: false })
    }
  },

  // 注册
  async handleRegister() {
    const { regUsername, regName, regPassword, roles, roleIndex } = this.data
    if (!regUsername || !regName || !regPassword) {
      return wx.showToast({ title: '请填写完整', icon: 'none' })
    }
    this.setData({ loading: true })
    try {
      await app.request({
        url: '/auth/register',
        method: 'POST',
        data: {
          username: regUsername,
          nickname: regName,
          password: regPassword,
          userType: roleIndex === 1 ? 2 : 1
        }
      })
      wx.showToast({ title: '注册成功', icon: 'success' })
      setTimeout(() => {
        this.setData({ isRegister: false })
      }, 800)
    } catch (e) {
      console.error(e)
    } finally {
      this.setData({ loading: false })
    }
  }
})
