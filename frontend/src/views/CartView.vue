<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCart, removeCartItem, updateCartItem } from '../api/cart'
import { setCartCount } from '../stores/cart'
import { formatPrice } from '../utils/format'

const router = useRouter()
const cart = ref({ items: [], totalQuantity: 0, totalAmount: 0 })
const loading = ref(false)
const updatingId = ref(null)

const hasUnavailable = computed(() =>
  cart.value.items.some((item) =>
    item.status !== 'ON_SALE' ||
    Number(item.stock) <= 0 ||
    Number(item.quantity) > Number(item.stock)
  )
)

async function loadCart() {
  loading.value = true
  try {
    const data = await getCart()
    cart.value = data
    setCartCount(data?.totalQuantity)
  } catch (err) {
    ElMessage.error(err.message || '购物车加载失败')
  } finally {
    loading.value = false
  }
}

async function handleQuantityChange(item) {
  if (!item.quantity) {
    item.quantity = 1
    return
  }
  updatingId.value = item.itemId
  try {
    const data = await updateCartItem(item.itemId, item.quantity)
    cart.value = data
    setCartCount(data?.totalQuantity)
  } catch (err) {
    ElMessage.error(err.message || '数量修改失败')
    await loadCart()
  } finally {
    updatingId.value = null
  }
}

async function handleRemove(item) {
  try {
    await ElMessageBox.confirm(`确定从购物车移除“${item.name}”吗？`, '移除商品', {
      confirmButtonText: '移除',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }

  try {
    const data = await removeCartItem(item.itemId)
    cart.value = data
    setCartCount(data?.totalQuantity)
    ElMessage.success('已移除商品')
  } catch (err) {
    ElMessage.error(err.message || '移除失败')
  }
}

function goCheckout() {
  if (!cart.value.items.length) {
    ElMessage.warning('购物车为空')
    return
  }
  router.push('/checkout')
}

onMounted(loadCart)
</script>

<template>
  <div class="cart-page">
    <div class="page-head">
      <h1>购物车</h1>
      <span class="cart-count">共 {{ cart.totalQuantity }} 件商品</span>
    </div>

    <el-card v-loading="loading" shadow="never" class="cart-card">
      <el-empty v-if="!loading && !cart.items.length" description="购物车还是空的">
        <el-button type="primary" @click="router.push('/products')">去挑选商品</el-button>
      </el-empty>

      <template v-else>
        <el-alert
          v-if="hasUnavailable"
          type="warning"
          :closable="false"
          show-icon
          title="购物车中有已下架或库存不足的商品，请调整数量或移除后再结算。"
          class="cart-alert"
        />

        <el-table :data="cart.items" row-key="itemId">
          <el-table-column label="商品" min-width="320">
            <template #default="{ row }">
              <div class="product-cell">
                <el-image
                  v-if="row.coverImage"
                  :src="row.coverImage"
                  :alt="row.name"
                  fit="cover"
                  class="product-image"
                >
                  <template #error>
                    <div class="image-fallback">暂无图片</div>
                  </template>
                </el-image>
                <div v-else class="image-fallback">暂无图片</div>
                <div class="product-meta">
                  <router-link
                    class="product-name"
                    :to="{ name: 'product-detail', params: { id: row.productId } }"
                  >
                    {{ row.name }}
                  </router-link>
                  <div class="product-subtitle">{{ row.subtitle }}</div>
                  <el-tag v-if="row.status !== 'ON_SALE'" type="danger" size="small">已下架</el-tag>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="单价" width="130">
            <template #default="{ row }">¥{{ formatPrice(row.price) }}</template>
          </el-table-column>

          <el-table-column label="数量" width="170">
            <template #default="{ row }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                :max="Number(row.stock) > 0 ? Number(row.stock) : 1"
                :disabled="row.status !== 'ON_SALE' || Number(row.stock) <= 0 || updatingId === row.itemId"
                size="small"
                @change="handleQuantityChange(row)"
              />
            </template>
          </el-table-column>

          <el-table-column label="小计" width="130">
            <template #default="{ row }">
              <span class="subtotal">¥{{ formatPrice(row.subtotal) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="danger" @click="handleRemove(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <el-button @click="router.push('/products')">继续购物</el-button>
          <div class="total-area">
            <span class="total-label">合计：</span>
            <span class="total-value">¥{{ formatPrice(cart.totalAmount) }}</span>
            <el-button
              type="primary"
              size="large"
              :disabled="hasUnavailable"
              @click="goCheckout"
            >
              去结算
            </el-button>
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.cart-page {
  max-width: 1120px;
  margin: 0 auto;
}

.page-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0;
  font-size: 28px;
}

.cart-count {
  color: #6b7280;
  font-size: 14px;
}

.cart-card {
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.cart-alert {
  margin-bottom: 16px;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 14px;
}

.product-image,
.image-fallback {
  width: 76px;
  height: 76px;
  border-radius: 8px;
  flex-shrink: 0;
  overflow: hidden;
  background: #eef2f7;
}

.image-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 12px;
}

.product-meta {
  min-width: 0;
}

.product-name {
  color: #111827;
  font-weight: 600;
  text-decoration: none;
}

.product-name:hover {
  color: #0f766e;
}

.product-subtitle {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.subtotal {
  color: #dc2626;
  font-weight: 600;
}

.cart-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-top: 22px;
}

.total-area {
  display: flex;
  align-items: center;
  gap: 12px;
}

.total-label {
  color: #6b7280;
}

.total-value {
  color: #dc2626;
  font-size: 26px;
  font-weight: 700;
}
</style>
