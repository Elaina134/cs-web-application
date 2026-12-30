<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCategories } from '../../api/products'
import {
  deleteAdminProduct,
  getAdminProducts,
  updateAdminProductStatus
} from '../../api/adminProducts'
import { formatPrice } from '../../utils/format'
import {
  PRODUCT_STATUS_OPTIONS,
  productStatusTagType,
  productStatusText
} from '../../utils/product'

const router = useRouter()
const categories = ref([])
const products = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const loading = ref(false)
const filters = reactive({
  keyword: '',
  topCategoryId: '',
  subCategoryId: '',
  status: ''
})

const subCategories = computed(() => {
  if (filters.topCategoryId) {
    const top = categories.value.find((item) => String(item.id) === String(filters.topCategoryId))
    return top?.children || []
  }
  return categories.value.flatMap((top) =>
    (top.children || []).map((child) => ({
      ...child,
      label: `${top.name} / ${child.name}`
    }))
  )
})

async function loadCategories() {
  try {
    categories.value = (await getCategories()) || []
  } catch (err) {
    ElMessage.error(err.message || '分类加载失败')
  }
}

async function loadProducts() {
  loading.value = true
  try {
    const data = await getAdminProducts({
      keyword: filters.keyword.trim(),
      topCategoryId: filters.topCategoryId,
      categoryId: filters.subCategoryId,
      status: filters.status,
      page: page.value,
      size: size.value
    })
    products.value = data?.list || []
    total.value = data?.total || 0
  } catch (err) {
    ElMessage.error(err.message || '商品加载失败')
  } finally {
    loading.value = false
  }
}

function search() {
  page.value = 1
  loadProducts()
}

function handleTopChange() {
  filters.subCategoryId = ''
  search()
}

function reset() {
  filters.keyword = ''
  filters.topCategoryId = ''
  filters.subCategoryId = ''
  filters.status = ''
  search()
}

async function toggleStatus(row) {
  const nextStatus = row.status === 'ON_SALE' ? 'OFF_SHELF' : 'ON_SALE'
  try {
    await updateAdminProductStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 'ON_SALE' ? '商品已上架' : '商品已下架')
    loadProducts()
  } catch (err) {
    ElMessage.error(err.message || '商品状态修改失败')
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除商品“${row.name}”吗？删除后前台将不再展示，历史订单不受影响。`,
      '删除商品',
      {
        confirmButtonText: '删除商品',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  try {
    await deleteAdminProduct(row.id)
    ElMessage.success('商品已删除')
    loadProducts()
  } catch (err) {
    ElMessage.error(err.message || '商品删除失败')
  }
}

onMounted(async () => {
  await loadCategories()
  await loadProducts()
})
</script>

<template>
  <div class="admin-products-page">
    <div class="page-head">
      <div>
        <h1>商品管理</h1>
        <span class="total-note">共 {{ total }} 件商品</span>
      </div>
      <el-button type="primary" @click="router.push({ name: 'admin-product-new' })">
        新增商品
      </el-button>
    </div>

    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" class="filter-form" @submit.prevent="search">
        <el-form-item label="名称">
          <el-input
            v-model="filters.keyword"
            placeholder="商品名称或副标题"
            clearable
            style="width: 200px"
            @keyup.enter="search"
          />
        </el-form-item>
        <el-form-item label="一级分类">
          <el-select
            v-model="filters.topCategoryId"
            placeholder="全部一级分类"
            clearable
            style="width: 150px"
            @change="handleTopChange"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="二级分类">
          <el-select
            v-model="filters.subCategoryId"
            placeholder="全部二级分类"
            clearable
            style="width: 190px"
            @change="search"
          >
            <el-option
              v-for="category in subCategories"
              :key="category.id"
              :label="category.label || category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="filters.status"
            placeholder="全部商品"
            clearable
            style="width: 130px"
            @change="search"
          >
            <el-option
              v-for="option in PRODUCT_STATUS_OPTIONS"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="products" stripe>
        <el-table-column label="封面" width="90">
          <template #default="{ row }">
            <el-image
              v-if="row.coverImage"
              :src="row.coverImage"
              :alt="row.name"
              fit="cover"
              class="product-image"
            >
              <template #error>
                <div class="image-fallback">暂无</div>
              </template>
            </el-image>
            <div v-else class="image-fallback">暂无</div>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="product-name">{{ row.name }}</div>
            <div class="muted">{{ row.subtitle || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="分类" min-width="170">
          <template #default="{ row }">
            <div>{{ row.topCategoryName || '-' }}</div>
            <div class="muted">{{ row.subCategoryName || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="120">
          <template #default="{ row }">¥{{ formatPrice(row.price) }}</template>
        </el-table-column>
        <el-table-column label="库存" prop="stock" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="productStatusTagType(row.status)">
              {{ productStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="更新时间" prop="updatedAt" width="170" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status !== 'DELETED'">
              <el-button
                link
                type="primary"
                @click="router.push({ name: 'admin-product-edit', params: { id: row.id } })"
              >
                编辑
              </el-button>
              <el-button link type="primary" @click="toggleStatus(row)">
                {{ row.status === 'ON_SALE' ? '下架' : '上架' }}
              </el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
            <span v-else class="muted">已删除</span>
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
          @current-change="loadProducts"
          @size-change="search"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.admin-products-page {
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

.total-note {
  display: inline-block;
  margin-left: 12px;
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

.product-image,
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

.product-name {
  font-weight: 600;
  color: #111827;
}

.muted {
  margin-top: 4px;
  color: #6b7280;
  font-size: 12px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
