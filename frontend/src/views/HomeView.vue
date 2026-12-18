<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getCategories, getProducts } from '../api/products'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const categories = ref([])
const products = ref([])
const keyword = ref('')
const loading = ref(false)
const error = ref('')

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const [categoryList, productPage] = await Promise.all([
      getCategories(),
      getProducts({ page: 1, size: 8, sort: 'newest' })
    ])
    categories.value = categoryList || []
    products.value = productPage?.list || []
  } catch (err) {
    error.value = err.message || '商品数据加载失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

function search() {
  const value = keyword.value.trim()
  router.push({
    name: 'products',
    query: value ? { keyword: value } : {}
  })
}

function goCategory(categoryId) {
  router.push({
    name: 'products',
    query: { categoryId: String(categoryId) }
  })
}

onMounted(loadData)
</script>

<template>
  <div class="home-page" v-loading="loading">
    <section class="hero">
      <el-tag type="success" effect="plain">精选好物</el-tag>
      <h1>星槎商城</h1>
      <p class="subtitle">发现好物，品质生活</p>
      <p class="muted">
        汇聚数码、家电、家居、服饰、食品等丰富品类，为您提供便捷的购物体验。
      </p>
      <div class="search-row">
        <el-input
          v-model="keyword"
          size="large"
          placeholder="搜索商品名称、分类或关键字"
          clearable
          @keyup.enter="search"
        />
        <el-button type="primary" size="large" @click="search">搜索</el-button>
      </div>
    </section>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
      class="section-gap"
    />

    <section class="section">
      <div class="section-head">
        <h2>商品分类</h2>
        <span class="section-note">全部分类</span>
      </div>
      <el-row :gutter="12">
        <el-col
          v-for="category in categories"
          :key="category.id"
          :xs="12"
          :sm="8"
          :md="6"
          :lg="4"
        >
          <el-card
            shadow="hover"
            class="category-card"
            @click="goCategory(category.id)"
          >
            <div class="category-name">{{ category.name }}</div>
            <div class="category-count">{{ category.children?.length || 0 }} 个品类</div>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <section class="section">
      <div class="section-head">
        <h2>最新商品</h2>
        <el-button text type="primary" @click="router.push('/products')">查看全部</el-button>
      </div>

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
      <el-empty v-else-if="!loading" description="暂无商品数据" />
    </section>
  </div>
</template>

<style scoped>
.home-page {
  max-width: 1180px;
  margin: 0 auto;
}

.hero {
  padding: 42px 40px;
  margin-bottom: 24px;
  border-radius: 18px;
  background: linear-gradient(135deg, #0f766e 0%, #115e59 55%, #134e4a 100%);
  color: #ffffff;
  box-shadow: 0 16px 40px rgba(15, 118, 110, 0.18);
}

.hero h1 {
  margin: 18px 0 12px;
  font-size: 42px;
  letter-spacing: 4px;
}

.subtitle {
  margin: 0 0 12px;
  font-size: 18px;
}

.muted {
  margin: 0;
  color: rgba(255, 255, 255, 0.78);
  line-height: 1.8;
}

.search-row {
  display: flex;
  gap: 10px;
  margin-top: 24px;
  max-width: 680px;
}

.search-row .el-input {
  flex: 1;
}

.section {
  margin-top: 30px;
}

.section-gap {
  margin-top: 20px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-head h2 {
  margin: 0;
  font-size: 24px;
  color: #0f172a;
}

.section-note {
  color: #6b7280;
  font-size: 13px;
}

.category-card {
  margin-bottom: 12px;
  border-radius: 12px;
  cursor: pointer;
  border: 1px solid #e5e7eb;
  text-align: center;
}

.category-card :deep(.el-card__body) {
  padding: 18px 10px;
}

.category-name {
  font-size: 16px;
  font-weight: 600;
  color: #0f766e;
}

.category-count {
  margin-top: 6px;
  font-size: 12px;
  color: #6b7280;
}

.product-cell {
  margin-bottom: 16px;
}

@media (max-width: 768px) {
  .hero {
    padding: 32px 24px;
  }

  .hero h1 {
    font-size: 32px;
  }

  .search-row {
    flex-direction: column;
  }
}
</style>
