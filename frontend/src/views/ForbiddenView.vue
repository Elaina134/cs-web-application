<template>
  <div class="auth-page">
    <el-result icon="warning" title="403" sub-title="无权访问该页面">
      <template #extra>
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>
