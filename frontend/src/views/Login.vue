<template>
  <div class="login-page">
    <div class="login-left">
      <div class="brand-area">
        <h1 class="brand-title">莲池区社区团购</h1>
        <p class="brand-sub">保定市莲池区 · 新鲜直达 · 邻里共享</p>
      </div>
    </div>
    <div class="login-right">
      <div class="form-box">
        <h2 class="form-title">{{ isRegister ? '注册账号' : '账号登录' }}</h2>
        <p class="form-desc">{{ isRegister ? '填写以下信息完成注册' : '欢迎回来，请登录您的账号' }}</p>

        <el-form v-if="!isRegister" :model="loginForm" :rules="loginRules" ref="loginFormRef">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="用户名" size="large" prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="密码" size="large" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" class="submit-btn" @click="handleLogin" :loading="loading">登 录</el-button>
          </el-form-item>
        </el-form>

        <el-form v-else :model="registerForm" :rules="registerRules" ref="registerFormRef">
          <el-form-item prop="username">
            <el-input v-model="registerForm.username" placeholder="用户名" size="large" prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="name">
            <el-input v-model="registerForm.name" placeholder="姓名" size="large" prefix-icon="Postcard" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="密码" size="large" prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" size="large" prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="role">
            <el-select v-model="registerForm.role" placeholder="选择角色" size="large" style="width:100%">
              <el-option label="供应商" value="供应商" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" class="submit-btn" @click="handleRegister" :loading="loading">注 册</el-button>
          </el-form-item>
        </el-form>

        <div class="switch-row">
          <span>{{ isRegister ? '已有账号？' : '还没有账号？' }}</span>
          <a href="javascript:;" @click="isRegister = !isRegister">{{ isRegister ? '去登录' : '立即注册' }}</a>
        </div>
      </div>
      <p class="footer-text">保定市莲池区社区团购管理系统</p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const isRegister = ref(false)
const loginFormRef = ref()
const registerFormRef = ref()

const loginForm = ref({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const registerForm = ref({ username: '', name: '', password: '', confirmPassword: '', role: '供应商' })
const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await request.post('/auth/login', loginForm.value)
      const { user, menus } = res.data
      sessionStorage.setItem('user', JSON.stringify(user))
      sessionStorage.setItem('menus', JSON.stringify(menus))
      ElMessage.success('登录成功')
      // 跳转到第一个可用菜单页面
      let firstPath = '/dashboard'
      if (menus && menus.length > 0) {
        const first = menus[0]
        if (first.children && first.children.length > 0) {
          firstPath = first.children[0].path || '/dashboard'
        } else if (first.path) {
          firstPath = first.path
        }
      }
      router.push(firstPath)
    } finally {
      loading.value = false
    }
  })
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await request.post('/auth/register', registerForm.value)
      ElMessage.success('注册成功，请登录')
      isRegister.value = false
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.login-left {
  flex: 1;
  background: url('/login-bg.jpg') center / cover no-repeat;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 60px;
}
.login-left::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,.55) 0%, rgba(0,0,0,.15) 50%, rgba(0,0,0,.05) 100%);
}
.brand-area {
  position: relative;
  z-index: 1;
  color: #fff;
}
.brand-title {
  font-size: 34px;
  font-weight: 700;
  margin: 0 0 12px;
  letter-spacing: 2px;
  text-shadow: 0 2px 12px rgba(0,0,0,.3);
}
.brand-sub {
  font-size: 15px;
  opacity: .85;
  margin: 0;
  letter-spacing: 3px;
  text-shadow: 0 1px 6px rgba(0,0,0,.3);
}

.login-right {
  width: 440px;
  flex-shrink: 0;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 44px;
  position: relative;
}

.form-box {
  width: 100%;
}
.form-title {
  font-size: 26px;
  font-weight: 600;
  color: #222;
  margin: 0 0 8px;
}
.form-desc {
  font-size: 14px;
  color: #999;
  margin: 0 0 36px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  font-size: 16px;
  letter-spacing: 6px;
  border-radius: 6px;
}

.switch-row {
  text-align: center;
  font-size: 14px;
  color: #999;
  margin-top: 4px;
}
.switch-row a {
  color: #409eff;
  text-decoration: none;
  margin-left: 4px;
}
.switch-row a:hover {
  text-decoration: underline;
}

.footer-text {
  position: absolute;
  bottom: 28px;
  font-size: 12px;
  color: #c0c4cc;
  margin: 0;
  letter-spacing: 1px;
}
</style>
