<template>
  <div style="padding: 50px; text-align: center;"> <!-- 可选：居中展示 -->
    <!-- 移除 el-col，直接使用 el-result，宽度自适应，文字正常 -->
    <el-result
      icon="error"
      title="404 Not Found"
      sub-title="你找的页面走丢了"
    >
      <template #extra>
        <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
/* 若需要调整容器居中，可添加以下样式（可选） */
div {
  padding: 20px;
}
</style>