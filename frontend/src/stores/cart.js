import { reactive } from 'vue'
import { getCart } from '../api/cart'
import { authState } from './auth'

export const cartState = reactive({
  count: 0,
  loaded: false
})

export function setCartCount(count) {
  cartState.count = Number(count) || 0
  cartState.loaded = true
}

export function clearCartCount() {
  cartState.count = 0
  cartState.loaded = true
}

export async function loadCartCount(force = false) {
  if (!authState.user || authState.user.role === 'ADMIN') {
    clearCartCount()
    return 0
  }
  if (cartState.loaded && !force) {
    return cartState.count
  }
  try {
    const cart = await getCart()
    setCartCount(cart?.totalQuantity)
  } catch {
    clearCartCount()
  }
  return cartState.count
}
