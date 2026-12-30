<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authState, loadCurrentUser, logout } from '../stores/auth'
import { cartState, clearCartCount, loadCartCount } from '../stores/cart'

const route = useRoute()
const router = useRouter()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/products')) return '/products'
  if (path.startsWith('/orders')) return '/orders'
  if (path.startsWith('/favorites')) return '/favorites'
  if (path.startsWith('/admin')) return '/admin'
  return path
})

const isAdmin = computed(() => authState.user?.role === 'ADMIN')

async function handleCommand(command) {
  if (command === 'profile' || command === 'wallet' || command === 'admin') {
    router.push(`/${command}`)
    return
  }
  if (command === 'logout') {
    await logout()
    clearCartCount()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

onMounted(async () => {
  await loadCurrentUser()
  if (authState.user) {
    await loadCartCount(true)
  }
})
</script>

<template>
  <el-container class="store-shell">
    <el-header class="store-header">
      <div class="brand" @click="router.push('/')">星槎商城</div>

      <el-menu
        class="store-menu"
        mode="horizontal"
        :default-active="activeMenu"
        :ellipsis="false"
        router
      >
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/products">全部商品</el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/cart">
          <el-badge :value="cartState.count" :hidden="!cartState.count" :max="99" class="cart-badge">
            购物车
          </el-badge>
        </el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/orders">我的订单</el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/favorites">我的收藏</el-menu-item>
        <el-menu-item v-if="!isAdmin" index="/wallet">我的钱包</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
        <el-menu-item v-if="isAdmin" index="/admin">管理后台</el-menu-item>
      </el-menu>

      <div class="header-actions">
        <template v-if="authState.user">
          <el-dropdown trigger="click" @command="handleCommand">
            <span class="user-entry">
              {{ authState.user.nickname || authState.user.username }}
              <span v-if="isAdmin" class="role-badge">管理员</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item v-if="!isAdmin" command="wallet">我的钱包</el-dropdown-item>
                <el-dropdown-item v-if="isAdmin" command="admin">管理后台</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button text @click="router.push('/login')">登录</el-button>
          <el-button type="primary" @click="router.push('/register')">注册</el-button>
        </template>
      </div>
    </el-header>

    <el-main class="store-main">
      <router-view />
    </el-main>

    <el-footer class="store-footer">
      星槎商城 · 品质生活，从这里开始
    </el-footer>
  </el-container>
</template>

<style scoped>
.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #0f766e;
  font-weight: 600;
  white-space: nowrap;
}

.role-badge {
  font-size: 11px;
  font-weight: 400;
  color: #92400e;
  background: #fef3c7;
  border-radius: 10px;
  padding: 2px 8px;
}

.cart-badge {
  display: inline-flex;
  align-items: center;
}
</style>
