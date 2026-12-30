<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getFavorites, removeFavorite } from '../api/favorites'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const products = ref([])
const loading = ref(false)
const error = ref('')

async function loadFavorites() {
  loading.value = true
  error.value = ''
  try {
    products.value = (await getFavorites()) || []
  } catch (err) {
    error.value = err.message || '收藏加载失败'
    products.value = []
  } finally {
    loading.value = false
  }
}

async function handleRemove(product) {
  try {
    await ElMessageBox.confirm(`确定取消收藏“${product.name}”吗？`, '取消收藏', {
      confirmButtonText: '取消收藏',
      cancelButtonText: '保留',
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await removeFavorite(product.id)
    products.value = products.value.filter((item) => item.id !== product.id)
    ElMessage.success('已取消收藏')
  } catch (err) {
    ElMessage.error(err.message || '取消收藏失败')
  }
}

onMounted(loadFavorites)
</script>

<template>
  <div class="favorites-page">
    <div class="page-head">
      <h1>我的收藏</h1>
      <span class="total-note">共 {{ products.length }} 件商品</span>
    </div>

    <el-alert
      v-if="error"
      :title="error"
      type="error"
      show-icon
      :closable="false"
      class="error-alert"
    />

    <div v-loading="loading" class="favorites-area">
      <el-row v-if="products.length" :gutter="16">
        <el-col
          v-for="product in products"
          :key="product.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <div class="favorite-cell">
            <ProductCard :product="product" />
            <el-button class="remove-button" text type="danger" @click="handleRemove(product)">
              取消收藏
            </el-button>
          </div>
        </el-col>
      </el-row>
      <el-empty v-else-if="!loading" description="还没有收藏商品">
        <el-button type="primary" @click="router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<style scoped>
.favorites-page {
  max-width: 1180px;
  margin: 0 auto;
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

.error-alert {
  margin-bottom: 16px;
}

.favorites-area {
  min-height: 220px;
}

.favorite-cell {
  margin-bottom: 16px;
}

.remove-button {
  width: 100%;
  margin-top: 2px;
}
</style>
