<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCart } from '../api/cart'
import { createOrder } from '../api/orders'
import { authState } from '../stores/auth'
import { setCartCount } from '../stores/cart'
import { formatPrice } from '../utils/format'

const router = useRouter()
const formRef = ref()
const cart = ref({ items: [], totalQuantity: 0, totalAmount: 0 })
const loading = ref(false)
const submitting = ref(false)

function createRequestId() {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
    return crypto.randomUUID()
  }
  return `req-${Date.now()}-${Math.random().toString(36).slice(2, 12)}`
}

const requestId = ref(createRequestId())

const form = reactive({
  recipientName: '',
  recipientPhone: '',
  shippingAddress: ''
})

const rules = {
  recipientName: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  recipientPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^[0-9+\-\s]{6,20}$/, message: '联系电话格式不正确', trigger: 'blur' }
  ],
  shippingAddress: [
    { required: true, message: '请输入收货地址', trigger: 'blur' },
    { min: 5, message: '收货地址至少 5 个字符', trigger: 'blur' }
  ]
}

async function loadCart() {
  loading.value = true
  try {
    cart.value = await getCart()
    setCartCount(cart.value?.totalQuantity)
  } catch (err) {
    ElMessage.error(err.message || '购物车加载失败')
  } finally {
    loading.value = false
  }
}

async function submitOrder() {
  if (!formRef.value) return
  if (!cart.value.items.length) {
    ElMessage.warning('购物车为空')
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const order = await createOrder({
      recipientName: form.recipientName.trim(),
      recipientPhone: form.recipientPhone.trim(),
      shippingAddress: form.shippingAddress.trim(),
      requestId: requestId.value
    })
    setCartCount(0)
    ElMessage.success('订单已提交，请完成支付')
    await router.replace({ name: 'pay', params: { orderNo: order.orderNo } })
  } catch (err) {
    ElMessage.error(err.message || '订单提交失败')
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  form.recipientName = authState.user?.nickname || authState.user?.username || ''
  form.recipientPhone = authState.user?.phone || ''
  await loadCart()
})
</script>

<template>
  <div class="checkout-page">
    <div class="page-head">
      <h1>确认订单</h1>
      <el-button text @click="router.push('/cart')">返回购物车</el-button>
    </div>

    <el-card v-loading="loading" shadow="never" class="checkout-card">
      <el-empty v-if="!loading && !cart.items.length" description="暂无待结算的商品">
        <el-button type="primary" @click="router.push('/products')">去挑选商品</el-button>
      </el-empty>

      <template v-else>
        <h2 class="section-title">商品清单</h2>
        <div class="item-list">
          <div v-for="item in cart.items" :key="item.itemId" class="item-row">
            <el-image
              v-if="item.coverImage"
              :src="item.coverImage"
              :alt="item.name"
              fit="cover"
              class="item-image"
            >
              <template #error>
                <div class="image-fallback">暂无图片</div>
              </template>
            </el-image>
            <div v-else class="image-fallback">暂无图片</div>
            <div class="item-info">
              <div class="item-name">{{ item.name }}</div>
              <div class="item-sub">{{ item.subtitle }}</div>
            </div>
            <div class="item-price">¥{{ formatPrice(item.price) }}</div>
            <div class="item-quantity">x {{ item.quantity }}</div>
            <div class="item-subtotal">¥{{ formatPrice(item.subtotal) }}</div>
          </div>
        </div>

        <h2 class="section-title">收货信息</h2>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="90px"
          class="address-form"
        >
          <el-form-item label="收货人" prop="recipientName">
            <el-input v-model="form.recipientName" maxlength="64" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" prop="recipientPhone">
            <el-input v-model="form.recipientPhone" maxlength="20" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="收货地址" prop="shippingAddress">
            <el-input
              v-model="form.shippingAddress"
              type="textarea"
              :rows="3"
              maxlength="255"
              show-word-limit
              placeholder="请输入详细收货地址"
            />
          </el-form-item>
        </el-form>

        <div class="submit-bar">
          <div class="total">
            <span>共 {{ cart.totalQuantity }} 件商品，合计</span>
            <strong>¥{{ formatPrice(cart.totalAmount) }}</strong>
          </div>
          <el-button
            type="primary"
            size="large"
            :loading="submitting"
            :disabled="!cart.items.length"
            @click="submitOrder"
          >
            提交订单
          </el-button>
        </div>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.checkout-page {
  max-width: 1040px;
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

.checkout-card {
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.section-title {
  margin: 0 0 14px;
  font-size: 18px;
  color: #111827;
}

.section-title:not(:first-child) {
  margin-top: 24px;
}

.item-list {
  border: 1px solid #eef2f7;
  border-radius: 10px;
  overflow: hidden;
}

.item-row {
  display: grid;
  grid-template-columns: 64px minmax(0, 1fr) 110px 70px 110px;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-bottom: 1px solid #eef2f7;
}

.item-row:last-child {
  border-bottom: none;
}

.item-image,
.image-fallback {
  width: 64px;
  height: 64px;
  border-radius: 8px;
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

.item-name {
  color: #111827;
  font-weight: 600;
}

.item-sub {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
}

.item-price {
  color: #4b5563;
}

.item-quantity {
  color: #6b7280;
}

.item-subtotal {
  color: #dc2626;
  font-weight: 600;
  text-align: right;
}

.address-form {
  max-width: 720px;
}

.submit-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 24px;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #eef2f7;
}

.total {
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #6b7280;
  font-size: 14px;
  text-align: right;
}

.total strong {
  color: #dc2626;
  font-size: 26px;
}

@media (max-width: 760px) {
  .item-row {
    grid-template-columns: 56px minmax(0, 1fr) 80px;
  }

  .item-quantity,
  .item-subtotal {
    display: none;
  }
}
</style>
