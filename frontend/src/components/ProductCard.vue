<script setup>
import { formatPrice } from '../utils/format'

defineProps({
  product: {
    type: Object,
    required: true
  }
})
</script>

<template>
  <router-link
    class="product-card"
    :to="{ name: 'product-detail', params: { id: product.id } }"
  >
    <div class="product-image-wrap">
      <el-image
        v-if="product.coverImage"
        class="product-image"
        :src="product.coverImage"
        :alt="product.name"
        fit="cover"
        lazy
      >
        <template #error>
          <div class="image-fallback">暂无图片</div>
        </template>
      </el-image>
      <div v-else class="image-fallback">暂无图片</div>
    </div>

    <div class="product-info">
      <el-tag v-if="product.subCategoryName" size="small" effect="plain" type="success">
        {{ product.subCategoryName }}
      </el-tag>
      <h3 class="product-name">{{ product.name }}</h3>
      <p class="product-subtitle">{{ product.subtitle }}</p>
      <div class="product-bottom">
        <span class="product-price">¥{{ formatPrice(product.price) }}</span>
        <span class="product-stock" :class="{ soldout: Number(product.stock) <= 0 }">
          {{ Number(product.stock) > 0 ? `库存 ${product.stock}` : '暂时售罄' }}
        </span>
      </div>
    </div>
  </router-link>
</template>

<style scoped>
.product-card {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
  color: inherit;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.12);
}

.product-image-wrap {
  width: 100%;
  aspect-ratio: 1 / 1;
  background: #eef2f7;
  overflow: hidden;
}

.product-image {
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
  background: #eef2f7;
}

.product-info {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.product-name {
  margin: 0;
  font-size: 16px;
  line-height: 1.5;
  color: #111827;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 48px;
}

.product-subtitle {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-bottom {
  margin-top: auto;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 8px;
}

.product-price {
  color: #dc2626;
  font-size: 20px;
  font-weight: 700;
}

.product-stock {
  color: #6b7280;
  font-size: 12px;
}

.product-stock.soldout {
  color: #dc2626;
}
</style>
