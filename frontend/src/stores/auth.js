import { reactive } from 'vue'
import { getCurrentUser, logout as logoutApi } from '../api/auth'

export const authState = reactive({
  user: null,
  loaded: false,
  loading: null
})

/**
 * 读取当前 Session 用户。公共页面即使未登录或后端暂不可用也不报错。
 */
export async function loadCurrentUser(force = false) {
  if (authState.loaded && !force) {
    return authState.user
  }
  if (authState.loading) {
    return authState.loading
  }

  authState.loading = getCurrentUser()
    .then((user) => {
      authState.user = user
      return user
    })
    .catch(() => {
      authState.user = null
      return null
    })
    .finally(() => {
      authState.loaded = true
      authState.loading = null
    })

  return authState.loading
}

export function setUser(user) {
  authState.user = user
  authState.loaded = true
}

export function clearUser() {
  authState.user = null
  authState.loaded = true
}

export async function logout() {
  try {
    await logoutApi()
  } catch {
    // Session 已过期时仍清理前端状态。
  } finally {
    clearUser()
  }
}
