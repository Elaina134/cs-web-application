<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { cancelAdminOrder, getAdminOrder, shipAdminOrder } from '../../api/adminOrders'
import { orderStatusTagType, orderStatusText } from '../../utils/order'
import { formatPrice } from '../../utils/format'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(false)
const error = ref('')
const shipFormRef = ref()
const shipLoading = ref(false)
const cancelLoading = ref(false)

const shipForm = reactive({
  shippingCompany: '',
  trackingNo: ''
})

const shipRules = {
  shippingCompany: [{ required: true, message: '请输入物流公司', trigger: 'blur' }],
  trackingNo: [{ required: true, message: '请输入物流单号', trigger: 'blur' }]
}

async function loadOrder() {
  loading.value = true
  error.value = ''
  try {
    order.value = await getAdminOrder(route.params.orderNo)
  } catch (err) {
    error.value = err.message || '订单加载失败'
    order.value = null
  } finally {
    loading.value = false
  }
}

async function submitShip() {
  if (!shipFormRef.value) return
  const valid = await shipFormRef.value.validate().catch(() => false)
  if (!valid) return
  shipLoading.value = true
  try {
    order.value = await shipAdminOrder(order.value.orderNo, {
      shippingCompany: shipForm.shippingCompany.trim(),
      trackingNo: shipForm.trackingNo.trim()
    })
    ElMessage.success('订单已发货')
  } catch (err) {
    ElMessage.error(err.message || '发货失败')
  } finally {
    shipLoading.value = false
  }
}

async function handleCancel() {
  try {
    await ElMessageBox.confirm('确定取消该未支付订单吗？取消后会返还库存。', '取消订单', {
      confirmButtonText: '取消订单',
      cancelButtonText: '再想想',
      type: 'warning'
    })
  } catch {
    return
  }
  cancelLoading.value = true
  try {
    order.value = await cancelAdminOrder(order.value.orderNo)
    ElMessage.success('订单已取消')
  } catch (err) {
    ElMessage.error(err.message || '取消订单失败')
  } finally {
    cancelLoading.value = false
  }
}

onMounted(loadOrder)
</script>

<template>
  <div class="admin-order-detail" v-loading="loading">
    <div class="page-head">
      <h1>订单详情</h1>
      <el-button @click="router.push({ name: 'admin-orders' })">返回订单列表</el-button>
    </div>

    <el-result v-if="error" icon="warning" title="无法查看订单" :sub-title="error" />

    <template v-else-if="order">
      <el-card shadow="never" class="detail-card">
        <div class="order-head">
          <div>
            <div class="order-no">订单号：{{ order.orderNo }}</div>
            <div class="order-time">下单时间：{{ order.createdAt }}</div>
          </div>
          <el-tag :type="orderStatusTagType(order.status)" size="large">
            {{ orderStatusText(order.status) }}
          </el-tag>
        </div>

        <div class="actions">
          <el-button
            v-if="order.status === 'PENDING_PAYMENT'"
            type="danger"
            plain
            :loading="cancelLoading"
            @click="handleCancel"
          >
            取消未支付订单
          </el-button>
        </div>

        <el-divider />

        <el-descriptions :column="2" border>
          <el-descriptions-item label="买家">{{ order.buyerUsername }}</el-descriptions-item>
          <el-descriptions-item label="买家邮箱">{{ order.buyerEmail }}</el-descriptions-item>
          <el-descriptions-item label="收货人">{{ order.recipientName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.recipientPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.shippingAddress }}</el-descriptions-item>
          <el-descriptions-item label="订单金额">
            <span class="amount">¥{{ formatPrice(order.totalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="商品件数">{{ order.itemCount }}</el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ order.paymentMethod }}</el-descriptions-item>
          <el-descriptions-item label="支付单号">{{ order.paymentNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ order.paidAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ order.shippedAt || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="detail-card">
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
                <span>{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">¥{{ formatPrice(row.unitPrice) }}</template>
          </el-table-column>
          <el-table-column label="数量" prop="quantity" width="80" />
          <el-table-column label="小计" width="120">
            <template #default="{ row }">¥{{ formatPrice(row.subtotal) }}</template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card v-if="order.status === 'PAID'" shadow="never" class="detail-card">
        <template #header>
          <div class="card-title">发货</div>
        </template>
        <el-form
          ref="shipFormRef"
          :model="shipForm"
          :rules="shipRules"
          label-width="90px"
          class="ship-form"
        >
          <el-form-item label="物流公司" prop="shippingCompany">
            <el-input v-model="shipForm.shippingCompany" maxlength="64" placeholder="请输入物流公司" />
          </el-form-item>
          <el-form-item label="物流单号" prop="trackingNo">
            <el-input v-model="shipForm.trackingNo" maxlength="64" placeholder="请输入物流单号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="shipLoading" @click="submitShip">确认发货</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card v-if="order.shippingCompany || order.trackingNo" shadow="never" class="detail-card">
        <template #header>
          <div class="card-title">物流信息</div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="物流公司">{{ order.shippingCompany || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ order.trackingNo || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.admin-order-detail {
  min-height: 300px;
}

.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0;
  font-size: 26px;
}

.detail-card {
  margin-bottom: 16px;
  border-radius: 10px;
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

.actions {
  margin-top: 14px;
}

.amount {
  color: #dc2626;
  font-weight: 600;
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
  width: 48px;
  height: 48px;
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

.ship-form {
  max-width: 620px;
}
</style>
