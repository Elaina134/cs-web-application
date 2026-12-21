<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrder, payOrder } from '../api/orders'
import { getWallet } from '../api/wallet'
import { orderStatusTagType, orderStatusText } from '../utils/order'
import { formatPrice } from '../utils/format'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const wallet = ref(null)
const loading = ref(false)
const error = ref('')
const payPassword = ref('')
const paying = ref(false)

const isPending = computed(() => order.value?.status === 'PENDING_PAYMENT')
const hasPayPassword = computed(() => Boolean(wallet.value?.payPasswordSet))
const enoughBalance = computed(
  () => Number(wallet.value?.balance || 0) >= Number(order.value?.totalAmount || 0)
)

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const [orderData, walletData] = await Promise.all([
      getOrder(route.params.orderNo),
      getWallet()
    ])
    order.value = orderData
    wallet.value = walletData
  } catch (err) {
    error.value = err.message || '订单加载失败'
    order.value = null
  } finally {
    loading.value = false
  }
}

async function submitPayment() {
  if (!/^\d{6}$/.test(payPassword.value)) {
    ElMessage.warning('请输入 6 位支付密码')
    return
  }
  paying.value = true
  try {
    await payOrder(order.value.orderNo, payPassword.value)
    ElMessage.success('支付成功')
    payPassword.value = ''
    await router.replace({ name: 'order-detail', params: { orderNo: order.value.orderNo } })
  } catch (err) {
    if (err.status === 409) {
      ElMessage.warning(err.message || '订单已支付')
      await router.replace({ name: 'order-detail', params: { orderNo: order.value.orderNo } })
      return
    }
    ElMessage.error(err.message || '支付失败')
    await loadData()
  } finally {
    paying.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="pay-page" v-loading="loading">
    <el-page-header class="page-header" content="订单支付" @back="router.back()" />

    <el-result v-if="error" icon="warning" title="无法加载订单" :sub-title="error">
      <template #extra>
        <el-button type="primary" @click="router.push('/orders')">查看我的订单</el-button>
      </template>
    </el-result>

    <template v-else-if="order">
      <el-card shadow="never" class="pay-card">
        <div class="order-head">
          <div>
            <div class="order-no">订单号：{{ order.orderNo }}</div>
            <div class="order-time">下单时间：{{ order.createdAt }}</div>
          </div>
          <el-tag :type="orderStatusTagType(order.status)" size="large">
            {{ orderStatusText(order.status) }}
          </el-tag>
        </div>

        <el-divider />

        <div class="pay-summary">
          <div class="pay-amount">
            <span>应付金额</span>
            <strong>¥{{ formatPrice(order.totalAmount) }}</strong>
          </div>
          <div class="seller-info">
            <div>支付方式：星槎钱包</div>
            <div>商品数量：{{ order.itemCount }} 件</div>
            <div>收货人：{{ order.recipientName }} {{ order.recipientPhone }}</div>
          </div>
        </div>

        <template v-if="isPending">
          <el-alert
            v-if="!hasPayPassword"
            type="warning"
            :closable="false"
            show-icon
            title="尚未设置支付密码，请先到钱包页面设置支付密码。"
            class="pay-alert"
          >
            <template #default>
              <el-button type="primary" plain size="small" @click="router.push('/wallet')">
                去设置支付密码
              </el-button>
            </template>
          </el-alert>

          <el-alert
            v-if="hasPayPassword && !enoughBalance"
            type="warning"
            :closable="false"
            show-icon
            title="钱包余额不足，无法完成支付。"
            class="pay-alert"
          />

          <div class="wallet-balance">
            钱包余额：<strong>¥{{ formatPrice(wallet?.balance) }}</strong>
            <el-button link type="primary" @click="router.push('/wallet')">查看钱包</el-button>
          </div>

          <div class="password-row">
            <el-input
              v-model="payPassword"
              type="password"
              size="large"
              maxlength="6"
              show-password
              placeholder="请输入 6 位支付密码"
              autocomplete="off"
              class="password-input"
              @keyup.enter="submitPayment"
            />
            <el-button
              type="primary"
              size="large"
              :loading="paying"
              :disabled="!hasPayPassword || !enoughBalance"
              @click="submitPayment"
            >
              确认支付
            </el-button>
          </div>
        </template>

        <el-alert
          v-else
          :type="order.status === 'CANCELLED' ? 'error' : 'success'"
          :closable="false"
          show-icon
          :title="`当前订单状态：${orderStatusText(order.status)}，无需支付。`"
          class="pay-alert"
        />

        <div class="order-actions">
          <el-button @click="router.push({ name: 'order-detail', params: { orderNo: order.orderNo } })">
            查看订单详情
          </el-button>
          <el-button @click="router.push('/orders')">返回我的订单</el-button>
        </div>
      </el-card>

      <el-card shadow="never" class="items-card">
        <template #header>
          <div class="card-title">商品清单</div>
        </template>
        <div v-for="item in order.items" :key="`${item.productId}-${item.unitPrice}`" class="item-row">
          <el-image
            v-if="item.productImage"
            :src="item.productImage"
            :alt="item.productName"
            fit="cover"
            class="item-image"
          >
            <template #error>
              <div class="image-fallback">暂无图片</div>
            </template>
          </el-image>
          <div v-else class="image-fallback">暂无图片</div>
          <div class="item-name">{{ item.productName }}</div>
          <div class="item-price">¥{{ formatPrice(item.unitPrice) }}</div>
          <div class="item-quantity">x {{ item.quantity }}</div>
          <div class="item-subtotal">¥{{ formatPrice(item.subtotal) }}</div>
        </div>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.pay-page {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 16px;
}

.pay-card,
.items-card {
  margin-bottom: 18px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.order-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.order-no {
  font-size: 16px;
  font-weight: 600;
  color: #111827;
}

.order-time {
  margin-top: 6px;
  color: #6b7280;
  font-size: 13px;
}

.pay-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.pay-amount span {
  display: block;
  color: #6b7280;
  font-size: 13px;
}

.pay-amount strong {
  color: #dc2626;
  font-size: 34px;
}

.seller-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: #4b5563;
  font-size: 13px;
  text-align: right;
}

.pay-alert {
  margin-top: 18px;
}

.wallet-balance {
  margin-top: 18px;
  color: #4b5563;
}

.wallet-balance strong {
  color: #111827;
}

.password-row {
  display: flex;
  gap: 12px;
  margin-top: 16px;
}

.password-input {
  max-width: 260px;
}

.order-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.item-row {
  display: grid;
  grid-template-columns: 56px minmax(0, 1fr) 100px 60px 100px;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #eef2f7;
}

.item-row:last-child {
  border-bottom: none;
}

.item-image,
.image-fallback {
  width: 56px;
  height: 56px;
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
  font-weight: 600;
  color: #111827;
}

.item-price,
.item-quantity {
  color: #6b7280;
}

.item-subtotal {
  text-align: right;
  color: #dc2626;
  font-weight: 600;
}

@media (max-width: 720px) {
  .pay-summary {
    flex-direction: column;
    align-items: flex-start;
  }

  .seller-info {
    text-align: left;
  }

  .password-row {
    flex-direction: column;
  }

  .item-row {
    grid-template-columns: 48px minmax(0, 1fr) 80px;
  }

  .item-price,
  .item-quantity {
    display: none;
  }
}
</style>
