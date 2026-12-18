<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories, getProducts } from '../api/products'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()

const categories = ref([])
const products = ref([])
const total = ref(0)
const loading = ref(false)
const error = ref('')

const query = reactive({
  keyword: '',
  categoryId: '',
  minPrice: '',
  maxPrice: '',
  sort: 'newest',
  page: 1,
  size: 12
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
  error.value = ''
  try {
    const params = {
      page: query.page,
      size: query.size,
      sort: query.sort
    }
    if (query.keyword.trim()) params.keyword = query.keyword.trim()
    if (query.categoryId) params.categoryId = query.categoryId
    if (query.minPrice !== '') params.minPrice = query.minPrice
    if (query.maxPrice !== '') params.maxPrice = query.maxPrice

    const pageData = await getProducts(params)
    products.value = pageData?.list || []
    total.value = pageData?.total || 0
  } catch (err) {
    error.value = err.message || '商品加载失败'
    products.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadProducts()
}

function handleReset() {
  query.keyword = ''
  query.categoryId = ''
  query.minPrice = ''
  query.maxPrice = ''
  query.sort = 'newest'
  query.page = 1
  query.size = 12
  loadProducts()
}

function handleSizeChange() {
  query.page = 1
  loadProducts()
}

onMounted(async () => {
  if (typeof route.query.categoryId === 'string') {
    query.categoryId = route.query.categoryId
  }
  if (typeof route.query.keyword === 'string') {
    query.keyword = route.query.keyword
  }
  await loadCategories()
  await loadProducts()
})
</script>

<template>
  <div class="product-list-page">
    <el-card shadow="never" class="filter-card">
      <div class="filter-grid">
        <el-input
          v-model="query.keyword"
          placeholder="搜索商品名称、描述"
          clearable
          @keyup.enter="handleSearch"
        />

        <el-select
          v-model="query.categoryId"
          placeholder="全部分类"
          clearable
          @change="handleSearch"
        >
          <el-option label="全部分类" value="" />
          <el-option-group
            v-for="category in categories"
            :key="category.id"
            :label="category.name"
          >
            <el-option
              :label="`${category.name}（全部）`"
              :value="String(category.id)"
            />
            <el-option
              v-for="child in category.children || []"
              :key="child.id"
              :label="child.name"
              :value="String(child.id)"
            />
          </el-option-group>
        </el-select>

        <el-input
          v-model="query.minPrice"
          placeholder="最低价"
          clearable
          inputmode="decimal"
        />
        <el-input
          v-model="query.maxPrice"
          placeholder="最高价"
          clearable
          inputmode="decimal"
        />

        <el-select v-model="query.sort" @change="handleSearch">
          <el-option label="最新上架" value="newest" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
        </el-select>

        <div class="filter-actions">
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>
    </el-card>

    <div class="result-head">
      <span>共 <strong>{{ total }}</strong> 件商品</span>
    </div>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
      class="result-alert"
    />

    <div v-loading="loading" class="product-area">
      <el-row v-if="products.length" :gutter="16">
        <el-col
          v-for="product in products"
          :key="product.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <div class="product-cell">
            <ProductCard :product="product" />
          </div>
        </el-col>
      </el-row>
      <el-empty v-else-if="!loading" description="没有找到符合条件的商品" />
    </div>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[12, 24, 36]"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="loadProducts"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<style scoped>
.product-list-page {
  max-width: 1180px;
  margin: 0 auto;
}

.filter-card {
  border-radius: 12px;
  border: 1px solid #e5e7eb;
}

.filter-grid {
  display: grid;
  grid-template-columns: minmax(200px, 1.4fr) minmax(180px, 1fr) 110px 110px minmax(150px, 0.8fr) auto;
  gap: 12px;
  align-items: center;
}

.filter-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.result-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin: 20px 0 12px;
  color: #4b5563;
  font-size: 14px;
}

.result-head strong {
  color: #dc2626;
  font-size: 18px;
}

.tip {
  color: #9ca3af;
  font-size: 12px;
}

.result-alert {
  margin-bottom: 16px;
}

.product-area {
  min-height: 220px;
}

.product-cell {
  margin-bottom: 16px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin: 10px 0 30px;
}

@media (max-width: 1080px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .filter-actions {
    justify-content: flex-start;
  }
}

@media (max-width: 640px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }

  .result-head {
    align-items: flex-start;
    flex-direction: column;
  }

  .pager {
    justify-content: center;
    overflow-x: auto;
  }
}
</style>
