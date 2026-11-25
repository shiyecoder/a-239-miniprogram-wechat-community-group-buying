<template>
  <div class="profile-page">
    <el-row :gutter="16">
      <!-- 左侧：个人资料 -->
      <el-col :span="14">
        <div class="card">
          <h3 class="card-title">个人资料</h3>
          <div class="profile-body">
            <div class="avatar-area">
              <el-upload action="/api/file/upload" :show-file-list="false" :on-success="handleAvatarUpload" accept="image/*">
                <div class="avatar-wrap">
                  <el-avatar :size="80" :src="avatarUrl" class="the-avatar">
                    <el-icon :size="32"><UserFilled /></el-icon>
                  </el-avatar>
                  <div class="avatar-mask">
                    <el-icon :size="18"><Camera /></el-icon>
                    <span>更换</span>
                  </div>
                </div>
              </el-upload>
              <span class="avatar-name">{{ form.nickname || form.username }}</span>
              <el-tag size="small" type="info">{{ form.roleName }}</el-tag>
            </div>
            <el-form :model="form" :rules="profileRules" ref="profileFormRef" label-width="72px" class="info-form">
              <el-form-item label="用户名">
                <el-input v-model="form.username" disabled />
              </el-form-item>
              <el-form-item label="姓名" prop="nickname">
                <el-input v-model="form.nickname" placeholder="请输入姓名" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="form.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="form.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleSaveProfile" :loading="saving">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </el-col>

      <!-- 右侧：修改密码 -->
      <el-col :span="10">
        <div class="card">
          <h3 class="card-title">修改密码</h3>
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="80px" class="pwd-form">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePwd" :loading="pwdLoading">确认修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const profileFormRef = ref()
const pwdFormRef = ref()
const saving = ref(false)
const pwdLoading = ref(false)
const form = ref({})
const pwdForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const profileRules = {
  nickname: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const avatarUrl = computed(() => {
  const av = form.value.avatar
  if (!av) return ''
  if (av.startsWith('http') || av.startsWith('/upload/')) return av
  return '/upload/' + av
})

const loadUser = () => {
  const u = sessionStorage.getItem('user')
  if (u) form.value = JSON.parse(u)
}

const handleAvatarUpload = async (res) => {
  if (res.code === 200) {
    form.value.avatar = res.data
    await request.put('/user/update', { id: form.value.id, avatar: form.value.avatar })
    sessionStorage.setItem('user', JSON.stringify(form.value))
    ElMessage.success('头像更新成功')
  }
}

const handleSaveProfile = () => {
  profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      await request.put('/user/update', form.value)
      sessionStorage.setItem('user', JSON.stringify(form.value))
      ElMessage.success('保存成功')
    } finally {
      saving.value = false
    }
  })
}

const handleChangePwd = () => {
  pwdFormRef.value.validate(async (valid) => {
    if (!valid) return
    pwdLoading.value = true
    try {
      await request.post('/auth/updatePassword', {
        userId: form.value.id,
        oldPassword: pwdForm.value.oldPassword,
        newPassword: pwdForm.value.newPassword
      })
      ElMessage.success('密码修改成功，请重新登录')
      sessionStorage.clear()
      router.push('/login')
    } finally {
      pwdLoading.value = false
    }
  })
}

onMounted(() => loadUser())
</script>

<style scoped>
.profile-page {
  max-width: 960px;
}
.card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
  height: 100%;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 24px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}
.profile-body {
  display: flex;
  gap: 32px;
}
.avatar-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}
.avatar-wrap {
  position: relative;
  cursor: pointer;
  border-radius: 50%;
  overflow: hidden;
}
.the-avatar {
  background: #409eff;
}
.avatar-mask {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,0.45);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 12px;
  gap: 2px;
  opacity: 0;
  transition: opacity 0.25s;
}
.avatar-wrap:hover .avatar-mask {
  opacity: 1;
}
.avatar-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}
.info-form {
  flex: 1;
  min-width: 0;
}
.pwd-form {
  padding-top: 4px;
}
</style>
