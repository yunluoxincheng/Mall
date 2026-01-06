<template>
  <div v-if="breadcrumb && breadcrumb.length > 0" class="category-breadcrumb">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
      <el-breadcrumb-item
        v-for="(item, index) in breadcrumb"
        :key="item.id"
        :to="index < breadcrumb.length - 1 ? { name: 'Category', params: { id: item.id } } : undefined"
      >
        {{ item.name }}
      </el-breadcrumb-item>
    </el-breadcrumb>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { getCategoryBreadcrumb } from '../api/manager'

const props = defineProps({
  categoryId: {
    type: Number,
    required: true
  }
})

const breadcrumb = ref([])

// 加载面包屑数据
const loadBreadcrumb = async () => {
  if (!props.categoryId) return

  try {
    const response = await getCategoryBreadcrumb(props.categoryId)
    if (response.data && response.data.success) {
      breadcrumb.value = response.data.data || []
    }
  } catch (error) {
    console.error('加载分类面包屑失败:', error)
    breadcrumb.value = []
  }
}

// 监听 categoryId 变化
watch(() => props.categoryId, () => {
  loadBreadcrumb()
}, { immediate: true })

// 初始化
onMounted(() => {
  loadBreadcrumb()
})
</script>

<style scoped>
.category-breadcrumb {
  padding: 12px 0;
}

.category-breadcrumb :deep(.el-breadcrumb__item) {
  font-size: 14px;
}

.category-breadcrumb :deep(.el-breadcrumb__inner) {
  color: #666;
  cursor: pointer;
}

.category-breadcrumb :deep(.el-breadcrumb__inner:hover) {
  color: #409eff;
}

.category-breadcrumb :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #333;
  cursor: default;
}
</style>
