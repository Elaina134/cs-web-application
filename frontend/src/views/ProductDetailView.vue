<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct } from '../api/products'
import { addCartItem } from '../api/cart'
import { addFavorite, getFavorites, removeFavorite } from '../api/favorites'
import { createReview, getProductReviews } from '../api/reviews'
import { authState, loadCurrentUser } from '../stores/auth'
import { setCartCount } from '../stores/cart'
import { formatPrice } from '../utils/format'

const route = useRoute()
const router = useRouter()
const product = ref(null)
const loading = ref(false)
const adding = ref(false)
const quantity = ref(1)
const error = ref('')
const favorited = ref(false)
const favoriteLoading = ref(false)
const reviews = ref([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const reviewSize = ref(5)
const reviewLoading = ref(false)
const reviewSubmitting = ref(false)
const reviewForm = reactive({
  rating: 5,
  content: ''
})

const isCustomer = computed(() => authState.user?.role === 'CUSTOMER')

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

async function loadFavorites() {
  if (!authState.user || authState.user.role !== 'CUSTOMER') {
    favorited.value = false
    return
  }
  try {
    const list = await getFavorites()
    favorited.value = (list || []).some(
      (item) => Number(item.id) === Number(route.params.id)
    )
  } catch {
    favorited.value = false
  }
}

async function handleFavorite() {
  if (!authState.user) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (authState.user.role === 'ADMIN') {
    ElMessage.warning('管理员账号不参与收藏')
    return
  }
  favoriteLoading.value = true
  try {
    if (favorited.value) {
      await removeFavorite(Number(route.params.id))
      favorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(Number(route.params.id))
      favorited.value = true
      ElMessage.success('已收藏商品')
    }
  } catch (err) {
    ElMessage.error(err.message || '收藏操作失败')
  } finally {
    favoriteLoading.value = false
  }
}

async function loadReviews() {
  reviewLoading.value = true
  try {
    const data = await getProductReviews(route.params.id, {
      page: reviewPage.value,
      size: reviewSize.value
    })
    reviews.value = data?.list || []
    reviewTotal.value = data?.total || 0
  } catch {
    reviews.value = []
    reviewTotal.value = 0
  } finally {
    reviewLoading.value = false
  }
}

async function submitReview() {
  if (!authState.user) {
    router.push({ name: 'login', query: { redirect: route.fullPath } })
    return
  }
  if (authState.user.role === 'ADMIN') {
    ElMessage.warning('管理员账号不参与评价')
    return
  }
  if (!reviewForm.rating || !reviewForm.content.trim()) {
    ElMessage.warning('请选择评分并填写评价内容')
    return
  }
  reviewSubmitting.value = true
  try {
    await createReview({
      productId: Number(product.value.id),
      rating: reviewForm.rating,
      content: reviewForm.content.trim()
    })
    ElMessage.success('评价提交成功')
    reviewForm.rating = 5
    reviewForm.content = ''
    reviewPage.value = 1
    await Promise.all([loadReviews(), loadProduct()])
  } catch (err) {
    ElMessage.error(err.message || '评价提交失败')
  } finally {
    reviewSubmitting.value = false
  }
}

function changeReviewPage(page) {
  reviewPage.value = page
  loadReviews()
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

onMounted(async () => {
  if (!authState.loaded) {
    await loadCurrentUser()
  }
  await Promise.all([loadProduct(), loadFavorites(), loadReviews()])
})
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

          <div v-if="Number(product.reviewCount) > 0" class="rating-row">
            <el-rate
              :model-value="Number(product.averageRating || 0)"
              disabled
              allow-half
              text-color="#f59e0b"
            />
            <span class="rating-count">{{ product.reviewCount }} 条评价</span>
          </div>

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
            <el-button
              size="large"
              :type="favorited ? 'danger' : 'default'"
              plain
              :loading="favoriteLoading"
              @click="handleFavorite"
            >
              {{ favorited ? '已收藏' : '收藏商品' }}
            </el-button>
            <el-button size="large" @click="router.push('/products')">继续浏览</el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-empty v-else-if="!loading" description="商品不存在" />

    <el-card v-if="product" shadow="never" class="reviews-card">
      <template #header>
        <div class="reviews-title">
          商品评价
          <span>{{ product.reviewCount || 0 }} 条</span>
        </div>
      </template>

      <div v-if="!authState.user" class="review-login-tip">
        <span>登录后可以发表评价</span>
        <el-button
          type="primary"
          link
          @click="router.push({ name: 'login', query: { redirect: route.fullPath } })"
        >
          去登录
        </el-button>
      </div>

      <el-form v-else-if="isCustomer" class="review-form" @submit.prevent="submitReview">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            placeholder="分享你的使用体验"
          />
        </el-form-item>
        <div class="review-form-actions">
          <span class="review-tip">仅已完成订单的商品可以评价</span>
          <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">
            提交评价
          </el-button>
        </div>
      </el-form>

      <div v-else class="review-login-tip">管理员账号不参与商品评价</div>

      <el-divider />

      <div v-loading="reviewLoading">
        <div v-if="reviews.length" class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-head">
              <span class="reviewer">{{ review.reviewerName }}</span>
              <el-rate :model-value="Number(review.rating)" disabled />
              <span class="review-time">{{ review.createdAt }}</span>
            </div>
            <p class="review-content">{{ review.content }}</p>
          </div>
        </div>
        <el-empty v-else-if="!reviewLoading" description="暂无评价，欢迎分享使用体验" />
        <div v-if="reviewTotal > reviewSize" class="review-pager">
          <el-pagination
            :current-page="reviewPage"
            :page-size="reviewSize"
            :total="reviewTotal"
            layout="prev, pager, next"
            @current-change="changeReviewPage"
          />
        </div>
      </div>
    </el-card>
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

.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 12px;
}

.rating-count {
  color: #6b7280;
  font-size: 13px;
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

.reviews-card {
  margin-top: 18px;
  border-radius: 14px;
  border: 1px solid #e5e7eb;
}

.reviews-title {
  display: flex;
  align-items: baseline;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.reviews-title span {
  color: #6b7280;
  font-size: 13px;
  font-weight: 400;
}

.review-login-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #6b7280;
  font-size: 14px;
}

.review-form {
  max-width: 720px;
}

.review-form-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.review-tip {
  color: #9ca3af;
  font-size: 12px;
}

.review-item {
  padding: 14px 0;
  border-bottom: 1px solid #f1f5f9;
}

.review-item:last-child {
  border-bottom: none;
}

.review-head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.reviewer {
  font-weight: 600;
  color: #111827;
}

.review-time {
  margin-left: auto;
  color: #9ca3af;
  font-size: 12px;
}

.review-content {
  margin: 10px 0 0;
  color: #4b5563;
  line-height: 1.8;
  white-space: pre-wrap;
}

.review-pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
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
