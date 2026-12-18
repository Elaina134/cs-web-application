<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../api/auth'
import { authState, setUser } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  account: '',
  password: ''
})

const rules = {
  account: [{ required: true, message: '请输入用户名或邮箱', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const user = await login(form)
    setUser(user)
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string'
      ? route.query.redirect
      : (user.role === 'ADMIN' ? '/admin' : '/')
    await router.replace(redirect)
  } catch (err) {
    ElMessage.error(err.message || '登录失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (typeof route.query.username === 'string') {
    form.account = route.query.username
  }
  if (authState.user) {
    router.replace(authState.user.role === 'ADMIN' ? '/admin' : '/')
  }
})
</script>

<template>
  <div class="auth-page">
    <el-card class="auth-card" shadow="never">
      <div class="auth-brand">星槎商城</div>
      <h2>登录</h2>
      <p class="auth-tip">欢迎回来，请登录您的账户。</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleLogin"
      >
        <el-form-item label="账号" prop="account">
          <el-input
            v-model="form.account"
            size="large"
            placeholder="用户名或邮箱"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            size="large"
            type="password"
            placeholder="登录密码"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-button
          type="primary"
          size="large"
          class="submit-button"
          native-type="submit"
          :loading="loading"
        >
          登录
        </el-button>
      </el-form>

      <div class="auth-footer">
        <el-button text type="primary" @click="router.push('/register')">没有账号？去注册</el-button>
        <el-button text @click="router.push('/')">返回首页</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.auth-card {
  width: min(440px, 100%);
  border-radius: 16px;
  border: none;
  box-shadow: 0 16px 40px rgba(15, 23, 42, 0.1);
}

.auth-card :deep(.el-card__body) {
  padding: 32px;
}

.auth-brand {
  color: #0f766e;
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 2px;
}

h2 {
  margin: 18px 0 8px;
  font-size: 28px;
  color: #0f172a;
}

.auth-tip {
  margin: 0 0 22px;
  color: #6b7280;
  font-size: 14px;
}

.submit-button {
  width: 100%;
  margin-top: 8px;
}

.auth-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 18px;
}
</style>
