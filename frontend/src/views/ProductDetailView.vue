<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct } from '../api/products'
import { addCartItem } from '../api/cart'
import { authState } from '../stores/auth'
import { setCartCount } from '../stores/cart'
import { formatPrice } from '../utils/format'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const loading = ref(false)
const adding = ref(false)
const quantity = ref(1)
const error = ref('')

async function loadProduct() {
  loading.value = true
  error.value = ''
  try {
    product.value = await getProduct(route.params.id)
    quantity.value = 1
  } catch (err) {
    error.value = err.message || '商品加载失败'
    product.value = null
  } finally {
    loading.value = false
  }
}

async function handleAddToCart() {
  if (!authState.user) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (authState.user.role === 'ADMIN') {
    ElMessage.warning('管理员账号不参与购物')
    return
  }
  if (!product.value || Number(product.value.stock) <= 0) {
    return
  }

  adding.value = true
  try {
    const cart = await addCartItem({
      productId: Number(product.value.id),
      quantity: quantity.value
    })
    setCartCount(cart?.totalQuantity)
    ElMessage.success('已加入购物车')
    quantity.value = 1
  } catch (err) {
    ElMessage.error(err.message || '加入购物车失败')
  } finally {
    adding.value = false
  }
}

onMounted(loadProduct)
</script>

<template>
  <div class="detail-page" v-loading="loading">
    <el-page-header class="page-header" content="商品详情" @back="router.back()" />

    <el-result v-if="error" icon="warning" title="无法查看商品" :sub-title="error">
      <template #extra>
        <el-button type="primary" @click="router.push('/products')">返回商品列表</el-button>
      </template>
    </el-result>

    <el-card v-else-if="product" shadow="never" class="detail-card">
      <el-row :gutter="32">
        <el-col :xs="24" :md="10">
          <div class="image-wrap">
            <el-image
              v-if="product.coverImage"
              :src="product.coverImage"
              :alt="product.name"
              fit="cover"
              class="main-image"
            >
              <template #error>
                <div class="image-fallback">暂无图片</div>
              </template>
            </el-image>
            <div v-else class="image-fallback">暂无图片</div>
          </div>
        </el-col>

        <el-col :xs="24" :md="14">
          <div class="category-path">
            {{ product.topCategoryName }} / {{ product.subCategoryName }}
          </div>
          <h1>{{ product.name }}</h1>
          <p class="subtitle">{{ product.subtitle }}</p>

          <div class="price-row">
            <span class="price">¥{{ formatPrice(product.price) }}</span>
            <span v-if="Number(product.stock) > 0" class="stock">库存 {{ product.stock }}</span>
            <el-tag v-else type="danger">暂时售罄</el-tag>
          </div>

          <el-divider />

          <div class="description-block">
            <h3>商品描述</h3>
            <p class="description">{{ product.description || '暂无商品描述' }}</p>
          </div>

          <div class="detail-actions">
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="Number(product.stock)"
              :disabled="Number(product.stock) <= 0"
              size="large"
            />
            <el-button
              type="primary"
              size="large"
              :loading="adding"
              :disabled="Number(product.stock) <= 0"
              @click="handleAddToCart"
            >
              {{ Number(product.stock) > 0 ? '加入购物车' : '暂时售罄' }}
            </el-button>
            <el-button size="large" @click="router.push('/products')">继续浏览</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-empty v-else-if="!loading" description="商品不存在" />
  </div>
</template>

<style scoped>
.detail-page {
  max-width: 1120px;
  margin: 0 auto;
  min-height: 300px;
}

.page-header {
  margin-bottom: 16px;
}

.detail-card {
  border-radius: 14px;
  border: 1px solid #e5e7eb;
}

.image-wrap {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 12px;
  overflow: hidden;
  background: #eef2f7;
}

.main-image {
  width: 100%;
  height: 100%;
  display: block;
}

.image-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
}

.category-path {
  color: #0f766e;
  font-size: 14px;
  margin-bottom: 12px;
}

h1 {
  margin: 0 0 10px;
  font-size: 30px;
  line-height: 1.4;
  color: #0f172a;
}

.subtitle {
  margin: 0;
  color: #6b7280;
  line-height: 1.7;
}

.price-row {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-top: 22px;
}

.price {
  color: #dc2626;
  font-size: 34px;
  font-weight: 700;
}

.stock {
  color: #6b7280;
  font-size: 14px;
}

.description-block h3 {
  margin: 0 0 10px;
  font-size: 18px;
}

.description {
  margin: 0;
  color: #4b5563;
  line-height: 1.9;
  white-space: pre-wrap;
}

.detail-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 22px;
}

@media (max-width: 768px) {
  h1 {
    font-size: 24px;
  }

  .price {
    font-size: 28px;
  }
}
</style>
