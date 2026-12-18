<script setup>
defineProps({
  title: {
    type: String,
    required: true
  },
  description: {
    type: String,
    default: '暂无内容。'
  }
})
</script>

<template>
  <el-card shadow="never" class="page-card">
    <template #header>
      <div class="page-card-title">{{ title }}</div>
    </template>
    <el-empty :description="description" />
  </el-card>
</template>
