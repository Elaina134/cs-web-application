<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, confirmOrder, getOrder } from '../api/orders'
import { orderStatusTagType, orderStatusText } from '../utils/order'
import { formatPrice } from '../utils/format'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(false)
const error = ref('')

const timeline = computed(() => {
  if (!order.value) return []
  const events = [
    { label: '提交订单', time: order.value.createdAt, description: '订单已创建，等待支付' }
  ]
  if (order.value.paidAt) {
    events.push({ label: '支付成功', time: order.value.paidAt, description: '已通过星槎钱包完成支付' })
  }
  if (order.value.shippedAt) {
    events.push({
      label: '商品已发货',
      time: order.value.shippedAt,
      description: `物流公司：${order.value.shippingCompany || '-'}，物流单号：${order.value.trackingNo || '-'}`
    })
  }
  if (order.value.completedAt) {
    events.push({ label: '确认收货', time: order.value.completedAt, description: '订单已完成' })
  }
  if (order.value.cancelledAt) {
    events.push({
      label: '订单取消',
      time: order.value.cancelledAt,
      description: order.value.cancelReason || '订单已取消'
    })
  }
  return events
})

async function loadOrder() {
  loading.value = true
  error.value = ''
  try {
    order.value = await getOrder(route.params.orderNo)
  } catch (err) {
    error.value = err.message || '订单加载失败'
    order.value = null
  } finally {
    loading.value = false
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？订单取消后库存会返还。', '取消订单', {
      confirmButtonText: '取消订单',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    order.value = await cancelOrder(order.value.orderNo)
    ElMessage.success('订单已取消')
  } catch (err) {
    ElMessage.error(err.message || '取消订单失败')
  }
}

async function handleConfirm() {
  try {
    await ElMessageBox.confirm('确认已经收到商品吗？', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  try {
    order.value = await confirmOrder(order.value.orderNo)
    ElMessage.success('已确认收货')
  } catch (err) {
    ElMessage.error(err.message || '确认收货失败')
  }
}

onMounted(loadOrder)
</script>

<template>
  <div class="order-detail-page" v-loading="loading">
    <el-page-header class="page-header" content="订单详情" @back="router.back()" />

    <el-result v-if="error" icon="warning" title="无法查看订单" :sub-title="error">
      <template #extra>
        <el-button type="primary" @click="router.push('/orders')">查看我的订单</el-button>
      </template>
    </el-result>

    <template v-else-if="order">
      <el-card shadow="never" class="order-card">
        <div class="order-head">
          <div>
            <div class="order-no">订单号：{{ order.orderNo }}</div>
            <div class="order-time">下单时间：{{ order.createdAt }}</div>
          </div>
          <el-tag :type="orderStatusTagType(order.status)" size="large">
            {{ orderStatusText(order.status) }}
          </el-tag>
        </div>

        <div v-if="order.status === 'PENDING_PAYMENT' || order.status === 'SHIPPED'" class="head-actions">
          <el-button
            v-if="order.status === 'PENDING_PAYMENT'"
            type="primary"
            @click="router.push({ name: 'pay', params: { orderNo: order.orderNo } })"
          >
            去支付
          </el-button>
          <el-button
            v-if="order.status === 'PENDING_PAYMENT'"
            @click="handleCancel"
          >
            取消订单
          </el-button>
          <el-button
            v-if="order.status === 'SHIPPED'"
            type="primary"
            @click="handleConfirm"
          >
            确认收货
          </el-button>
        </div>

        <el-divider />

        <el-descriptions :column="2" border>
          <el-descriptions-item label="收货人">{{ order.recipientName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.recipientPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.shippingAddress }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ order.paymentMethod }}</el-descriptions-item>
          <el-descriptions-item label="支付单号">{{ order.paymentNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流公司">{{ order.shippingCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ order.trackingNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount">¥{{ formatPrice(order.totalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="商品数量">{{ order.itemCount }} 件</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="order-card">
        <template #header>
          <div class="card-title">商品清单</div>
        </template>
        <el-table :data="order.items" stripe>
          <el-table-column label="商品" min-width="300">
            <template #default="{ row }">
              <div class="product-cell">
                <el-image
                  v-if="row.productImage"
                  :src="row.productImage"
                  :alt="row.productName"
                  fit="cover"
                  class="product-image"
                >
                  <template #error>
                    <div class="image-fallback">暂无图片</div>
                  </template>
                </el-image>
                <div v-else class="image-fallback">暂无图片</div>
                <span class="product-name">{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="分类" prop="categoryName" width="130" />
          <el-table-column label="单价" width="130">
            <template #default="{ row }">¥{{ formatPrice(row.unitPrice) }}</template>
          </el-table-column>
          <el-table-column label="数量" prop="quantity" width="90" />
          <el-table-column label="小计" width="130">
            <template #default="{ row }">
              <span class="subtotal">¥{{ formatPrice(row.subtotal) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card shadow="never" class="order-card">
        <template #header>
          <div class="card-title">订单进度</div>
        </template>
        <el-timeline>
          <el-timeline-item
            v-for="(event, index) in timeline"
            :key="index"
            :timestamp="event.time"
            placement="top"
          >
            <div class="timeline-label">{{ event.label }}</div>
            <div class="timeline-desc">{{ event.description }}</div>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.order-detail-page {
  max-width: 1040px;
  margin: 0 auto;
  min-height: 300px;
}

.page-header {
  margin-bottom: 16px;
}

.order-card {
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
  color: #111827;
  font-size: 16px;
  font-weight: 600;
}

.order-time {
  margin-top: 6px;
  color: #6b7280;
  font-size: 13px;
}

.head-actions {
  display: flex;
  gap: 10px;
  margin-top: 16px;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image,
.image-fallback {
  width: 52px;
  height: 52px;
  border-radius: 8px;
  overflow: hidden;
  background: #eef2f7;
  flex-shrink: 0;
}

.image-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 12px;
}

.product-name {
  color: #111827;
  font-weight: 600;
}

.amount,
.subtotal {
  color: #dc2626;
  font-weight: 600;
}

.timeline-label {
  color: #111827;
  font-weight: 600;
}

.timeline-desc {
  margin-top: 4px;
  color: #6b7280;
  font-size: 13px;
}
</style>
