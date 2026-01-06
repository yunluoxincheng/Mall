<template>
  <div class="category-hover-nav">
    <!-- 一级分类横向导航 -->
    <div class="level1-categories" :class="{ 'mode-selector': mode === 'selector' }">
      <div
        v-for="category in level1Categories"
        :key="category.id"
        class="category-item"
        :class="{ active: activeCategoryId === category.id }"
        @mouseenter="handleLevel1Hover(category)"
        @mouseleave="startHideTimer"
        @click="handleCategoryClick(category)"
      >
        <span class="category-name">{{ category.name }}</span>
      </div>
    </div>

    <!-- 浮动窗口 -->
    <transition name="fade">
      <div
        v-if="hoveredLevel1 && showPanel"
        class="category-float-panel"
        :class="{ 'mode-selector': mode === 'selector' }"
        @mouseenter="cancelHideTimer"
        @mouseleave="startHideTimer"
      >
        <!-- 二级分类列表 -->
        <div class="level2-list">
          <div
            v-for="cat2 in level2Categories"
            :key="cat2.id"
            class="level2-item"
            :class="{ active: hoveredLevel2 && hoveredLevel2.id === cat2.id }"
            @mouseenter="handleLevel2Hover(cat2)"
            @click="handleCategoryClick(cat2)"
          >
            <span class="level2-name">{{ cat2.name }}</span>
            <el-icon v-if="cat2.children && cat2.children.length > 0" class="arrow-icon">
              <ArrowRight />
            </el-icon>
          </div>
        </div>

        <!-- 三级分类面板 -->
        <div v-if="hoveredLevel2 && level3Categories.length > 0" class="level3-panel">
          <div
            v-for="cat3 in level3Categories"
            :key="cat3.id"
            class="level3-item"
            @click="handleCategoryClick(cat3)"
          >
            {{ cat3.name }}
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import { getCategoryTree } from '../api/manager'

const props = defineProps({
  modelValue: {
    type: Number,
    default: null
  },
  mode: {
    type: String,
    default: 'navigation', // 'navigation' | 'selector'
    validator: (value) => ['navigation', 'selector'].includes(value)
  }
})

const emit = defineEmits(['update:modelValue', 'select'])

const router = useRouter()

// 数据状态
const categoryTree = ref([])
const activeCategoryId = ref(props.modelValue)
const hoveredLevel1 = ref(null)
const hoveredLevel2 = ref(null)
const showPanel = ref(false)

// 隐藏定时器
let hideTimer = null

// 一级分类（没有父分类或父分类为0）
const level1Categories = computed(() => {
  return categoryTree.value || []
})

// 当前悬停一级分类下的二级分类
const level2Categories = computed(() => {
  if (!hoveredLevel1.value) return []
  return hoveredLevel1.value.children || []
})

// 当前悬停二级分类下的三级分类
const level3Categories = computed(() => {
  if (!hoveredLevel2.value) return []
  return hoveredLevel2.value.children || []
})

// 加载分类树
const loadCategoryTree = async () => {
  try {
    const response = await getCategoryTree()
    console.log('分类树响应:', response)
    if (response.data && response.data.success) {
      categoryTree.value = response.data.data || []
      console.log('分类树数据:', categoryTree.value)
    } else {
      console.error('获取分类树失败:', response.data?.message)
    }
  } catch (error) {
    console.error('加载分类树失败:', error)
  }
}

// 处理一级分类悬停
const handleLevel1Hover = (category) => {
  cancelHideTimer()
  hoveredLevel1.value = category
  hoveredLevel2.value = null
  showPanel.value = true
}

// 处理二级分类悬停
const handleLevel2Hover = (category) => {
  cancelHideTimer()
  hoveredLevel2.value = category
}

// 处理分类点击
const handleCategoryClick = (category) => {
  cancelHideTimer()
  activeCategoryId.value = category.id
  showPanel.value = false
  hoveredLevel1.value = null
  hoveredLevel2.value = null

  emit('update:modelValue', category.id)
  emit('select', category)

  // 导航模式下不再自动跳转，由父组件决定行为
  // if (props.mode === 'navigation') {
  //   router.push({
  //     name: 'Category',
  //     params: { id: category.id }
  //   })
  // }
}

// 开始隐藏定时器
const startHideTimer = () => {
  cancelHideTimer()
  hideTimer = setTimeout(() => {
    showPanel.value = false
    hoveredLevel1.value = null
    hoveredLevel2.value = null
  }, 800) // 增加到 800ms，给用户足够时间从一级分类移动到悬浮面板
}

// 取消隐藏定时器
const cancelHideTimer = () => {
  if (hideTimer) {
    clearTimeout(hideTimer)
    hideTimer = null
  }
}

// 监听外部 modelValue 变化
watch(() => props.modelValue, (newValue) => {
  activeCategoryId.value = newValue
})

// 初始化
onMounted(() => {
  loadCategoryTree()
})
</script>

<style scoped>
.category-hover-nav {
  position: relative;
  display: inline-block;
}

.level1-categories {
  display: flex;
  gap: 20px;
}

.level1-categories.mode-selector {
  flex-direction: column;
  gap: 10px;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
  user-select: none;
}

.category-item:hover {
  background-color: #f5f5f5;
}

.category-item.active {
  background-color: #409eff;
  color: white;
}

.category-icon {
  width: 20px;
  height: 20px;
  object-fit: contain;
}

.category-name {
  font-size: 14px;
  white-space: nowrap;
}

/* selector 模式下的一级分类项更紧凑 */
.mode-selector .category-item {
  padding: 6px 12px;
  width: fit-content;
}

/* 浮动窗口 */
.category-float-panel {
  position: absolute;
  top: calc(100% + 5px);
  left: 0;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  display: flex;
  z-index: 1000;
  min-height: 200px;
  max-height: 500px;
  overflow-y: auto;
}

/* selector 模式下的浮动面板调整 - 显示在一级菜单右侧 */
.category-float-panel.mode-selector {
  flex-direction: row;
  top: 0;
  left: calc(100% + 5px);
}

.level2-list {
  width: 180px;
  padding: 10px 0;
  border-right: 1px solid #eee;
  flex-shrink: 0;
}

.level2-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 20px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.level2-item:hover,
.level2-item.active {
  background-color: #f5f5f5;
}

.level2-name {
  font-size: 14px;
  color: #333;
}

.arrow-icon {
  color: #999;
  font-size: 12px;
}

/* 三级分类面板 */
.level3-panel {
  width: 280px; /* 增加宽度从 200px 到 280px，让长文字有更多空间 */
  padding: 10px;
  display: grid;
  grid-template-columns: repeat(2, 1fr); /* 两列布局 */
  gap: 8px;
  align-content: start;
}

.level3-item {
  padding: 8px 12px;
  font-size: 13px;
  color: #666;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
  white-space: normal; /* 允许文字换行，不再截断 */
  word-break: break-all; /* 长单词可以在任意位置断行 */
  line-height: 1.4; /* 设置行高让多行文字更美观 */
  text-align: left; /* 左对齐 */
}

.level3-item:hover {
  background-color: #409eff;
  color: white;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
