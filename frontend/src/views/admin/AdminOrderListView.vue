<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAdminOrders } from '../../api/adminOrders'
import { ORDER_STATUS_OPTIONS, orderStatusTagType, orderStatusText } from '../../utils/order'
import { formatPrice } from '../../utils/format'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const status = ref('')
const keyword = ref('')
const dateRange = ref([])
const loading = ref(false)

async function loadOrders() {
  loading.value = true
  try {
    const data = await getAdminOrders({
      status: status.value,
      keyword: keyword.value.trim(),
      startDate: dateRange.value?.[0] || '',
      endDate: dateRange.value?.[1] || '',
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

function search() {
  page.value = 1
  loadOrders()
}

function handlePageChange() {
  loadOrders()
}

onMounted(loadOrders)
</script>

<template>
  <div class="admin-orders-page">
    <div class="page-head">
      <h1>订单管理</h1>
      <span class="total-note">共 {{ total }} 笔订单</span>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" class="filter-form" @submit.prevent="search">
        <el-form-item label="状态">
          <el-select v-model="status" placeholder="全部状态" clearable style="width: 150px">
            <el-option
              v-for="option in ORDER_STATUS_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input
            v-model="keyword"
            placeholder="订单号 / 用户名 / 邮箱"
            clearable
            style="width: 240px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="下单日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 260px"
            @change="search"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="orders" stripe>
        <el-table-column label="订单号" prop="orderNo" min-width="230" />
        <el-table-column label="买家" min-width="180">
          <template #default="{ row }">
            <div>{{ row.buyerUsername }}</div>
            <div class="muted">{{ row.buyerEmail }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="orderStatusTagType(row.status)">{{ orderStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="130">
          <template #default="{ row }">¥{{ formatPrice(row.totalAmount) }}</template>
        </el-table-column>
        <el-table-column label="件数" prop="itemCount" width="80" />
        <el-table-column label="下单时间" prop="createdAt" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              @click="router.push({ name: 'admin-order-detail', params: { orderNo: row.orderNo } })"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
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
    </el-card>
  </div>
</template>

<style scoped>
.admin-orders-page {
  min-height: 300px;
}

.page-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0;
  font-size: 26px;
}

.total-note {
  color: #6b7280;
  font-size: 14px;
}

.filter-card,
.table-card {
  margin-bottom: 16px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.filter-form {
  margin-bottom: -18px;
}

.muted {
  color: #6b7280;
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
