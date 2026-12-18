<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需为 3-20 位', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 32, message: '密码长度需为 6-32 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: ['blur', 'change'] }
  ]
}

async function handleRegister() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await register({ ...form })
    ElMessage.success('注册成功，请登录')
    await router.push({ name: 'login', query: { username: form.username } })
  } catch (err) {
    ElMessage.error(err.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <el-card class="auth-card" shadow="never">
      <div class="auth-brand">星槎商城</div>
      <h2>注册</h2>
      <p class="auth-tip">创建您的账户，开启购物之旅。</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @submit.prevent="handleRegister"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            size="large"
            placeholder="3-20 位，注册后不可修改"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input
            v-model="form.email"
            size="large"
            placeholder="用于接收订单通知"
            autocomplete="email"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            size="large"
            type="password"
            placeholder="6-32 位"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            size="large"
            type="password"
            placeholder="请再次输入密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-button
          type="primary"
          size="large"
          class="submit-button"
          native-type="submit"
          :loading="loading"
        >
          注册
        </el-button>
      </el-form>

      <div class="auth-footer">
        <el-button text type="primary" @click="router.push('/login')">已有账号？去登录</el-button>
        <el-button text @click="router.push('/')">返回首页</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.auth-card {
  width: min(460px, 100%);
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
