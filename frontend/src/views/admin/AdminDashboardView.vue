<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getSalesReport } from '../../api/adminReport'
import { formatPrice } from '../../utils/format'

const loading = ref(false)
const error = ref('')
const report = ref(null)
const preset = ref('30')
const customRange = ref([])

function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

function presetRange(value) {
  const end = new Date()
  end.setHours(0, 0, 0, 0)
  const start = new Date(end)
  if (value === 'today') {
    return [formatDate(start), formatDate(end)]
  }
  if (value === '7') {
    start.setDate(start.getDate() - 6)
    return [formatDate(start), formatDate(end)]
  }
  start.setDate(start.getDate() - 29)
  return [formatDate(start), formatDate(end)]
}

function currentRange() {
  if (preset.value === 'custom') {
    return customRange.value.length === 2 ? customRange.value : presetRange('30')
  }
  return presetRange(preset.value)
}

async function loadReport() {
  loading.value = true
  error.value = ''
  try {
    const [startDate, endDate] = currentRange()
    report.value = await getSalesReport({ startDate, endDate })
  } catch (err) {
    error.value = err.message || '销售数据加载失败'
    ElMessage.error(error.value)
  } finally {
    loading.value = false
  }
}

function handlePresetChange() {
  if (preset.value === 'custom' && customRange.value.length !== 2) {
    customRange.value = presetRange('30')
  }
  loadReport()
}

const metrics = computed(() => report.value?.metrics || {
  salesAmount: 0,
  orderCount: 0,
  itemQuantity: 0,
  averageOrderValue: 0
})

const hasSales = computed(() => Number(metrics.value.orderCount) > 0)

const trend = computed(() => report.value?.trend || [])
const categories = computed(() => report.value?.categories || [])
const topProducts = computed(() => report.value?.topProducts || [])

const maxTrendAmount = computed(() =>
  Math.max(...trend.value.map((item) => Number(item.salesAmount) || 0), 0)
)

const maxCategoryAmount = computed(() =>
  Math.max(...categories.value.map((item) => Number(item.salesAmount) || 0), 0)
)

function barHeight(amount) {
  const value = Number(amount) || 0
  if (!maxTrendAmount.value || value <= 0) return '0%'
  return `${Math.max(4, Math.round((value / maxTrendAmount.value) * 100))}%`
}

function categoryBarWidth(amount) {
  const value = Number(amount) || 0
  if (!maxCategoryAmount.value || value <= 0) return '0%'
  return `${Math.max(4, Math.round((value / maxCategoryAmount.value) * 100))}%`
}

onMounted(() => {
  customRange.value = presetRange('30')
  loadReport()
})
</script>

<template>
  <div class="dashboard-page" v-loading="loading">
    <div class="page-head">
      <div>
        <h1>销售看板</h1>
        <span v-if="report" class="range-note">
          统计时间：{{ report.startDate }} 至 {{ report.endDate }}
        </span>
      </div>
      <div class="filter-row">
        <el-radio-group v-model="preset" @change="handlePresetChange">
          <el-radio-button value="today">今天</el-radio-button>
          <el-radio-button value="7">近 7 天</el-radio-button>
          <el-radio-button value="30">近 30 天</el-radio-button>
          <el-radio-button value="custom">自定义</el-radio-button>
        </el-radio-group>
        <el-date-picker
          v-if="preset === 'custom'"
          v-model="customRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :clearable="false"
          @change="loadReport"
        />
      </div>
    </div>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
      class="error-alert"
    />

    <div class="metric-grid">
      <el-card shadow="never" class="metric-card">
        <div class="metric-label">销售总额</div>
        <div class="metric-value amount">¥{{ formatPrice(metrics.salesAmount) }}</div>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <div class="metric-label">有效订单数</div>
        <div class="metric-value">{{ metrics.orderCount }}</div>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <div class="metric-label">销售件数</div>
        <div class="metric-value">{{ metrics.itemQuantity }}</div>
      </el-card>
      <el-card shadow="never" class="metric-card">
        <div class="metric-label">客单价</div>
        <div class="metric-value amount">¥{{ formatPrice(metrics.averageOrderValue) }}</div>
      </el-card>
    </div>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="card-title">销售趋势</div>
      </template>
      <div v-if="!hasSales" class="empty-tip">所选日期暂无有效销售数据</div>
      <div class="trend-chart" :class="{ empty: !hasSales }">
        <div
          v-for="(item, index) in trend"
          :key="item.saleDate"
          class="bar-column"
          :title="`${item.saleDate}：¥${formatPrice(item.salesAmount)}，${item.orderCount} 笔订单`"
        >
          <div class="bar-wrap">
            <div class="bar" :style="{ height: barHeight(item.salesAmount) }"></div>
          </div>
          <div class="bar-label">
            <span v-if="index % 5 === 0 || index === trend.length - 1">
              {{ item.saleDate.slice(5) }}
            </span>
          </div>
        </div>
      </div>
      <el-table :data="trend" size="small" max-height="260" stripe class="trend-table">
        <el-table-column label="日期" prop="saleDate" width="120" />
        <el-table-column label="销售金额">
          <template #default="{ row }">¥{{ formatPrice(row.salesAmount) }}</template>
        </el-table-column>
        <el-table-column label="订单数" prop="orderCount" width="100" />
        <el-table-column label="销售件数" prop="itemQuantity" width="110" />
      </el-table>
    </el-card>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="card-title">分类销售</div>
      </template>
      <el-table :data="categories" stripe>
        <el-table-column label="一级分类" prop="categoryName" min-width="150" />
        <el-table-column label="销售额" width="140">
          <template #default="{ row }">¥{{ formatPrice(row.salesAmount) }}</template>
        </el-table-column>
        <el-table-column label="销量" prop="itemQuantity" width="90" />
        <el-table-column label="订单数" prop="orderCount" width="90" />
        <el-table-column label="销售对比" min-width="200">
          <template #default="{ row }">
            <div class="category-bar">
              <div
                class="category-bar-inner"
                :style="{ width: categoryBarWidth(row.salesAmount) }"
              ></div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="card-title">热销商品 Top 10</div>
      </template>
      <el-table v-if="topProducts.length" :data="topProducts" stripe>
        <el-table-column type="index" label="#" width="55" />
        <el-table-column label="商品" min-width="280">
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
                  <div class="image-fallback">暂无</div>
                </template>
              </el-image>
              <div v-else class="image-fallback">暂无</div>
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="销售额" width="140">
          <template #default="{ row }">¥{{ formatPrice(row.salesAmount) }}</template>
        </el-table-column>
        <el-table-column label="销量" prop="itemQuantity" width="90" />
        <el-table-column label="订单数" prop="orderCount" width="90" />
      </el-table>
      <el-empty v-else description="暂无销售商品" />
    </el-card>
  </div>
</template>

<style scoped>
.dashboard-page {
  min-height: 300px;
}

.page-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 16px;
}

.page-head h1 {
  margin: 0;
  font-size: 26px;
}

.range-note {
  display: inline-block;
  margin-top: 6px;
  color: #6b7280;
  font-size: 13px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.error-alert {
  margin-bottom: 16px;
}

.metric-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.metric-card {
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.metric-label {
  color: #6b7280;
  font-size: 13px;
}

.metric-value {
  margin-top: 12px;
  color: #111827;
  font-size: 28px;
  font-weight: 700;
}

.metric-value.amount {
  color: #dc2626;
}

.chart-card {
  margin-bottom: 16px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
}

.empty-tip {
  margin-bottom: 12px;
  color: #9ca3af;
  font-size: 13px;
}

.trend-chart {
  display: flex;
  align-items: flex-end;
  gap: 4px;
  height: 220px;
  padding: 10px 4px 0;
  border-bottom: 1px solid #e5e7eb;
  overflow-x: auto;
}

.trend-chart.empty {
  opacity: 0.55;
}

.bar-column {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1 0 18px;
  min-width: 18px;
  height: 100%;
}

.bar-wrap {
  display: flex;
  align-items: flex-end;
  height: 190px;
  width: 100%;
}

.bar {
  width: 100%;
  min-height: 0;
  border-radius: 4px 4px 0 0;
  background: linear-gradient(180deg, #2dd4bf, #0f766e);
  transition: height 0.2s ease;
}

.bar-label {
  height: 22px;
  padding-top: 6px;
  color: #9ca3af;
  font-size: 11px;
  white-space: nowrap;
}

.trend-table {
  margin-top: 16px;
}

.category-bar {
  width: 100%;
  height: 10px;
  border-radius: 6px;
  background: #f1f5f9;
  overflow: hidden;
}

.category-bar-inner {
  height: 100%;
  border-radius: 6px;
  background: linear-gradient(90deg, #34d399, #0f766e);
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image,
.image-fallback {
  width: 44px;
  height: 44px;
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
  font-size: 11px;
}

@media (max-width: 1000px) {
  .metric-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 760px) {
  .page-head {
    flex-direction: column;
  }

  .filter-row {
    justify-content: flex-start;
  }
}
</style>
