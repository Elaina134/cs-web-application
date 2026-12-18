<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword, updateProfile } from '../api/auth'
import { authState, loadCurrentUser, logout, setUser } from '../stores/auth'

const router = useRouter()
const profileFormRef = ref()
const passwordFormRef = ref()
const profileLoading = ref(false)
const passwordLoading = ref(false)

const profileForm = reactive({
  nickname: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmNewPassword: ''
})

const isAdmin = computed(() => authState.user?.role === 'ADMIN')

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的新密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '新密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmNewPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: ['blur', 'change'] }
  ]
}

function fillProfile() {
  const user = authState.user
  if (!user) return
  profileForm.nickname = user.nickname || ''
  profileForm.phone = user.phone || ''
}

async function saveProfile() {
  profileLoading.value = true
  try {
    const user = await updateProfile({
      nickname: profileForm.nickname.trim(),
      phone: profileForm.phone.trim()
    })
    setUser(user)
    fillProfile()
    ElMessage.success('个人资料已更新')
  } catch (err) {
    ElMessage.error(err.message || '个人资料更新失败')
  } finally {
    profileLoading.value = false
  }
}

async function savePassword() {
  if (!passwordFormRef.value) return
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await changePassword({ ...passwordForm })
    ElMessage.success('登录密码已修改')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmNewPassword = ''
    passwordFormRef.value.clearValidate()
  } catch (err) {
    ElMessage.error(err.message || '密码修改失败')
  } finally {
    passwordLoading.value = false
  }
}

async function handleLogout() {
  await logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(async () => {
  if (!authState.user) {
    await loadCurrentUser(true)
  }
  fillProfile()
})
</script>

<template>
  <div class="profile-page">
    <el-card shadow="never" class="profile-card">
      <template #header>
        <div class="card-title">个人资料</div>
      </template>

      <el-descriptions :column="1" border class="basic-info">
        <el-descriptions-item label="用户名">{{ authState.user?.username }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ authState.user?.email }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          {{ isAdmin ? '管理员' : '顾客' }}
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ authState.user?.createdAt }}</el-descriptions-item>
      </el-descriptions>

      <el-form :model="profileForm" label-position="top" class="profile-form">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" maxlength="32" show-word-limit placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" maxlength="20" placeholder="请输入手机号" />
        </el-form-item>
        <el-button type="primary" :loading="profileLoading" @click="saveProfile">保存资料</el-button>
        <el-button v-if="!isAdmin" @click="router.push('/wallet')">查看我的钱包</el-button>
      </el-form>
    </el-card>

    <el-card shadow="never" class="profile-card">
      <template #header>
        <div class="card-title">修改登录密码</div>
      </template>

      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-position="top"
        @submit.prevent="savePassword"
      >
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password autocomplete="current-password" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmNewPassword">
          <el-input v-model="passwordForm.confirmNewPassword" type="password" show-password autocomplete="new-password" />
        </el-form-item>
        <el-button type="primary" native-type="submit" :loading="passwordLoading">修改密码</el-button>
      </el-form>
    </el-card>

    <div class="logout-row">
      <el-button type="danger" plain @click="handleLogout">退出登录</el-button>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  max-width: 900px;
  margin: 0 auto;
}

.profile-card {
  margin-bottom: 18px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #111827;
}

.basic-info {
  margin-bottom: 20px;
}

.profile-form {
  max-width: 520px;
}

.logout-row {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 30px;
}
</style>
