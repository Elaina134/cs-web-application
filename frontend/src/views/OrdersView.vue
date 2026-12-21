<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelOrder, confirmOrder, getOrders } from '../api/orders'
import { ORDER_STATUS_OPTIONS, orderStatusTagType, orderStatusText } from '../utils/order'
import { formatPrice } from '../utils/format'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const status = ref('')
const loading = ref(false)

async function loadOrders() {
  loading.value = true
  try {
    const data = await getOrders({
      status: status.value,
      page: page.value,
      size: size.value
    })
    orders.value = data?.list || []
    total.value = data?.total || 0
  } catch (err) {
    ElMessage.error(err.message || '订单加载失败')
  } finally {
    loading.value = false
  }
}

function handleStatusChange() {
  page.value = 1
  loadOrders()
}

function handlePageChange() {
  loadOrders()
}

async function handleCancel(order) {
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
    await cancelOrder(order.orderNo)
    ElMessage.success('订单已取消')
    await loadOrders()
  } catch (err) {
    ElMessage.error(err.message || '取消订单失败')
  }
}

async function handleConfirm(order) {
  try {
    await ElMessageBox.confirm('确认已经收到商品吗？', '确认收货', {
      confirmButtonText: '确认收货',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  try {
    await confirmOrder(order.orderNo)
    ElMessage.success('已确认收货')
    await loadOrders()
  } catch (err) {
    ElMessage.error(err.message || '确认收货失败')
  }
}

onMounted(loadOrders)
</script>

<template>
  <div class="orders-page">
    <div class="page-head">
      <h1>我的订单</h1>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-radio-group v-model="status" @change="handleStatusChange">
        <el-radio-button
          v-for="option in ORDER_STATUS_OPTIONS"
          :key="option.value"
          :value="option.value"
        >
          {{ option.label }}
        </el-radio-button>
      </el-radio-group>
    </el-card>

    <div v-loading="loading" class="order-list">
      <el-empty v-if="!loading && !orders.length" description="暂无订单记录">
        <el-button type="primary" @click="router.push('/products')">去挑选商品</el-button>
      </el-empty>

      <el-card v-for="order in orders" :key="order.orderNo" shadow="never" class="order-card">
        <div class="order-card-head">
          <div>
            <span class="order-no">{{ order.orderNo }}</span>
            <span class="order-time">{{ order.createdAt }}</span>
          </div>
          <el-tag :type="orderStatusTagType(order.status)">{{ orderStatusText(order.status) }}</el-tag>
        </div>

        <div class="order-items">
          <div v-for="item in order.items" :key="`${item.productId}-${item.unitPrice}`" class="order-item">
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
            <div class="item-quantity">x {{ item.quantity }}</div>
            <div class="item-price">¥{{ formatPrice(item.subtotal) }}</div>
          </div>
        </div>

        <div class="order-card-footer">
          <div class="order-total">
            共 {{ order.itemCount }} 件商品，合计 <strong>¥{{ formatPrice(order.totalAmount) }}</strong>
          </div>
          <div class="order-actions">
            <el-button
              v-if="order.status === 'PENDING_PAYMENT'"
              type="primary"
              @click="router.push({ name: 'pay', params: { orderNo: order.orderNo } })"
            >
              去支付
            </el-button>
            <el-button
              v-if="order.status === 'PENDING_PAYMENT'"
              @click="handleCancel(order)"
            >
              取消订单
            </el-button>
            <el-button
              v-if="order.status === 'SHIPPED'"
              type="primary"
              @click="handleConfirm(order)"
            >
              确认收货
            </el-button>
            <el-button @click="router.push({ name: 'order-detail', params: { orderNo: order.orderNo } })">
              订单详情
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div v-if="total > 0" class="pager">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="handlePageChange"
        @size-change="handlePageChange"
      />
    </div>
  </div>
</template>

<style scoped>
.orders-page {
  max-width: 1080px;
  margin: 0 auto;
}

.page-head h1 {
  margin: 0 0 16px;
  font-size: 28px;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.order-card {
  margin-bottom: 14px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.order-card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #eef2f7;
}

.order-no {
  color: #111827;
  font-weight: 600;
}

.order-time {
  margin-left: 14px;
  color: #6b7280;
  font-size: 13px;
}

.order-items {
  padding: 10px 0;
}

.order-item {
  display: grid;
  grid-template-columns: 54px minmax(0, 1fr) 60px 100px;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.item-image,
.image-fallback {
  width: 54px;
  height: 54px;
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

.item-quantity {
  color: #6b7280;
}

.item-price {
  color: #dc2626;
  font-weight: 600;
  text-align: right;
}

.order-card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding-top: 14px;
  border-top: 1px solid #eef2f7;
}

.order-total {
  color: #4b5563;
  font-size: 14px;
}

.order-total strong {
  color: #dc2626;
  font-size: 20px;
}

.order-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: flex-end;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;
}

@media (max-width: 760px) {
  .order-card-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .order-actions {
    justify-content: flex-start;
  }
}
</style>
