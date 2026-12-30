<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategories } from '../../api/products'
import {
  createAdminProduct,
  getAdminProduct,
  updateAdminProduct,
  uploadProductImage
} from '../../api/adminProducts'
const route = useRoute()
const router = useRouter()
const formRef = ref()
const categories = ref([])
const loading = ref(false)
const saving = ref(false)
const uploadLoading = ref(false)
const error = ref('')

const isEdit = computed(() => Boolean(route.params.id))

const form = reactive({
  name: '',
  subtitle: '',
  topCategoryId: '',
  categoryId: '',
  price: null,
  stock: 0,
  coverImage: '',
  description: '',
  status: 'ON_SALE'
})

const subCategories = computed(() => {
  if (!form.topCategoryId) return []
  const top = categories.value.find((item) => String(item.id) === String(form.topCategoryId))
  return top?.children || []
})

const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  topCategoryId: [{ required: true, message: '请选择一级分类', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择二级分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入商品库存', trigger: 'blur' }],
  coverImage: [{ required: true, message: '请上传商品封面图', trigger: 'change' }]
}

async function loadCategories() {
  categories.value = (await getCategories()) || []
}

async function loadProduct() {
  const data = await getAdminProduct(route.params.id)
  const top = categories.value.find((item) =>
    (item.children || []).some((child) => Number(child.id) === Number(data.categoryId))
  )
  Object.assign(form, {
    name: data.name || '',
    subtitle: data.subtitle || '',
    topCategoryId: top?.id || '',
    categoryId: data.categoryId || '',
    price: data.price !== null && data.price !== undefined ? Number(data.price) : null,
    stock: data.stock ?? 0,
    coverImage: data.coverImage || '',
    description: data.description || '',
    status: data.status === 'OFF_SHELF' ? 'OFF_SHELF' : 'ON_SALE'
  })
}

function handleTopChange() {
  form.categoryId = ''
  if (formRef.value) {
    formRef.value.clearValidate(['categoryId'])
  }
}

function beforeImageUpload(file) {
  const allowed = ['image/jpeg', 'image/png', 'image/webp']
  if (!allowed.includes(file.type)) {
    ElMessage.error('仅支持 jpg、png、webp 图片')
    return false
  }
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  return true
}

async function uploadImage(options) {
  uploadLoading.value = true
  try {
    const data = await uploadProductImage(options.file)
    form.coverImage = data.url
    if (formRef.value) {
      formRef.value.validateField('coverImage').catch(() => {})
    }
    ElMessage.success('封面图已上传')
    options.onSuccess?.(data)
  } catch (err) {
    ElMessage.error(err.message || '封面图上传失败')
    options.onError?.(err)
  } finally {
    uploadLoading.value = false
  }
}

async function save() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      subtitle: form.subtitle.trim(),
      categoryId: Number(form.categoryId),
      price: Number(form.price),
      stock: Number(form.stock),
      coverImage: form.coverImage,
      description: form.description.trim(),
      status: form.status
    }
    if (isEdit.value) {
      await updateAdminProduct(route.params.id, payload)
      ElMessage.success('商品已更新')
    } else {
      await createAdminProduct(payload)
      ElMessage.success('商品已创建')
    }
    router.push({ name: 'admin-products' })
  } catch (err) {
    ElMessage.error(err.message || '商品保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  loading.value = true
  error.value = ''
  try {
    await loadCategories()
    if (isEdit.value) {
      await loadProduct()
    }
  } catch (err) {
    error.value = err.message || '商品加载失败'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="admin-product-edit" v-loading="loading">
    <div class="page-head">
      <div>
        <h1>{{ isEdit ? '编辑商品' : '新增商品' }}</h1>
        <div class="page-subtitle">{{ isEdit ? '修改商品信息并保存' : '填写商品信息并上传封面图' }}</div>
      </div>
      <el-button @click="router.push({ name: 'admin-products' })">返回列表</el-button>
    </div>

    <el-result v-if="error" icon="warning" title="无法加载商品" :sub-title="error" />

    <el-card v-else shadow="never" class="edit-card">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        class="product-form"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" maxlength="128" show-word-limit placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品副标题">
          <el-input v-model="form.subtitle" maxlength="255" show-word-limit placeholder="请输入商品副标题" />
        </el-form-item>
        <el-form-item label="一级分类" prop="topCategoryId">
          <el-select v-model="form.topCategoryId" placeholder="请选择一级分类" @change="handleTopChange">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="二级分类" prop="categoryId">
          <el-select
            v-model="form.categoryId"
            placeholder="请选择二级分类"
            :disabled="!form.topCategoryId"
          >
            <el-option
              v-for="category in subCategories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品价格" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0.01"
            :precision="2"
            :step="1"
            controls-position="right"
            style="width: 220px"
          />
        </el-form-item>
        <el-form-item label="商品库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="0"
            :precision="0"
            controls-position="right"
            style="width: 220px"
          />
        </el-form-item>
        <el-form-item label="封面图" prop="coverImage">
          <div class="cover-uploader">
            <el-image
              v-if="form.coverImage"
              :src="form.coverImage"
              fit="cover"
              class="cover-preview"
            >
              <template #error>
                <div class="cover-empty">图片加载失败</div>
              </template>
            </el-image>
            <div v-else class="cover-empty">暂无封面</div>
            <div class="upload-actions">
              <el-upload
                :show-file-list="false"
                :before-upload="beforeImageUpload"
                :http-request="uploadImage"
                accept="image/jpeg,image/png,image/webp"
              >
                <el-button :loading="uploadLoading">
                  {{ form.coverImage ? '重新上传' : '上传封面' }}
                </el-button>
              </el-upload>
              <span class="upload-tip">支持 jpg、png、webp，单张不超过 2MB</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="7"
            maxlength="5000"
            show-word-limit
            placeholder="请输入商品描述"
          />
        </el-form-item>
        <el-form-item label="商品状态">
          <el-radio-group v-model="form.status">
            <el-radio value="ON_SALE">在售</el-radio>
            <el-radio value="OFF_SHELF">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="save">
            {{ isEdit ? '保存修改' : '创建商品' }}
          </el-button>
          <el-button @click="router.push({ name: 'admin-products' })">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.admin-product-edit {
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

.page-subtitle {
  margin-top: 6px;
  color: #6b7280;
  font-size: 13px;
}

.edit-card {
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.product-form {
  max-width: 760px;
  padding-top: 8px;
}

.cover-uploader {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.cover-preview,
.cover-empty {
  width: 150px;
  height: 150px;
  border-radius: 10px;
  overflow: hidden;
  background: #eef2f7;
  flex-shrink: 0;
}

.cover-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #94a3b8;
  font-size: 13px;
}

.upload-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 6px;
}

.upload-tip {
  color: #9ca3af;
  font-size: 12px;
}

:deep(.el-input-number .el-input__wrapper) {
  padding-left: 12px;
}
</style>
