<template>
  <div class="category-selector">
    <!-- 只读输入框作为触发器 -->
    <el-input
      :model-value="displayValue"
      placeholder="请选择商品分类"
      readonly
      @mouseenter="handleShowPicker"
      @click="handleShowPicker"
      @clear="handleClear"
      clearable
    >
      <template #suffix>
        <el-icon class="el-input__icon" style="cursor: pointer">
          <ArrowDown />
        </el-icon>
      </template>
    </el-input>

    <!-- 浮动分类选择器 -->
    <transition name="fade">
      <div
        v-if="showPicker"
        ref="pickerRef"
        class="category-picker"
        @mouseenter="cancelHideTimer"
        @mouseleave="startHideTimer"
      >
        <CategoryHoverNav
          :model-value="selectedCategoryId"
          mode="selector"
          @select="handleSelect"
          @update:model-value="handleUpdateValue"
        />
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { ArrowDown } from '@element-plus/icons-vue'
import CategoryHoverNav from '../../components/CategoryHoverNav.vue'

const props = defineProps({
  modelValue: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'change'])

const showPicker = ref(false)
const selectedCategoryId = ref(props.modelValue)
const selectedCategoryPath = ref('')

// 隐藏定时器
let hideTimer = null
let clickOutsideHandler = null

// 计算显示值
const displayValue = computed(() => {
  return selectedCategoryPath.value || '请选择商品分类'
})

// 显示选择器
const handleShowPicker = () => {
  cancelHideTimer()
  showPicker.value = true
  addClickOutsideListener()
}

// 隐藏选择器
const hidePicker = () => {
  showPicker.value = false
  removeClickOutsideListener()
}

// 开始隐藏定时器
const startHideTimer = () => {
  cancelHideTimer()
  hideTimer = setTimeout(() => {
    hidePicker()
  }, 200)
}

// 取消隐藏定时器
const cancelHideTimer = () => {
  if (hideTimer) {
    clearTimeout(hideTimer)
    hideTimer = null
  }
}

// 处理选择分类
const handleSelect = (category) => {
  selectedCategoryId.value = category.id
  buildCategoryPath(category)
  emit('update:modelValue', category.id)
  emit('change', category)
  hidePicker()
}

// 处理更新值
const handleUpdateValue = (value) => {
  selectedCategoryId.value = value
}

// 构建分类路径
const buildCategoryPath = (category) => {
  const path = []
  let current = category

  while (current) {
    path.unshift(current.name)
    // 如果有父级，需要从分类树中查找
    // 这里简化处理，实际项目中可能需要更复杂的逻辑
    if (current.parentId === 0 || !current.parentId) {
      break
    }
    // TODO: 从 categoryTree 中查找父分类
    current = null
  }

  selectedCategoryPath.value = path.join(' > ')
}

// 清除选择
const handleClear = () => {
  selectedCategoryId.value = null
  selectedCategoryPath.value = ''
  emit('update:modelValue', null)
  emit('change', null)
}

// 点击外部关闭
const handleClickOutside = (e) => {
  const pickerEl = document.querySelector('.category-picker')
  const inputEl = e.target.closest('.el-input')
  if (pickerEl && !pickerEl.contains(e.target) && !inputEl) {
    hidePicker()
  }
}

// 添加点击外部监听
const addClickOutsideListener = () => {
  if (!clickOutsideHandler) {
    clickOutsideHandler = handleClickOutside
    document.addEventListener('click', clickOutsideHandler, true)
  }
}

// 移除点击外部监听
const removeClickOutsideListener = () => {
  if (clickOutsideHandler) {
    document.removeEventListener('click', clickOutsideHandler, true)
    clickOutsideHandler = null
  }
}

// 监听外部值变化
watch(() => props.modelValue, (newValue) => {
  selectedCategoryId.value = newValue
  // 如果值为空，清空路径
  if (!newValue) {
    selectedCategoryPath.value = ''
  }
})

onBeforeUnmount(() => {
  removeClickOutsideListener()
  cancelHideTimer()
})
</script>

<style scoped>
.category-selector {
  position: relative;
  width: 100%;
}

.category-picker {
  position: absolute;
  top: calc(100% + 4px);
  left: 0;
  z-index: 2000;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  padding: 10px;
  min-width: 400px;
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

:deep(.el-input__inner) {
  cursor: pointer;
}

:deep(.el-input__icon) {
  cursor: pointer;
}
</style>
