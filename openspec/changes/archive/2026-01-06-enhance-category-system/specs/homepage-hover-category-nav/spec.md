# Spec: Homepage Hover Category Navigation

## ADDED Requirements

### Requirement: 首页悬停式三级分类导航
首页左侧分类导航 SHALL 支持鼠标悬停展开二级、三级分类的电商式交互体验，替换现有的硬编码分类字符串。

#### Scenario: 鼠标悬停一级分类显示子分类面板
**GIVEN** 用户访问首页，左侧显示一级分类列表（如"电子产品"、"家用电器"等）

**WHEN** 用户将鼠标悬停在某个一级分类上（如"电子产品"）

**THEN** 系统 SHALL 在分类栏右侧弹出悬浮面板，显示：
- 左侧：该一级分类下的所有二级分类（如"手机"、"电脑办公"、"摄影摄像"等）
- 右侧：初始为空或显示提示信息
- 面板样式：白色背景、阴影、毛玻璃效果

#### Scenario: 鼠标悬停二级分类显示三级分类
**GIVEN** 悬浮面板已显示，左侧列出二级分类

**WHEN** 用户将鼠标悬停在某个二级分类上（如"手机"）

**THEN** 系统 SHALL 在悬浮面板右侧显示该二级分类下的三级分类网格（如"智能手机"、"功能手机"、"手机配件"）

#### Scenario: 点击任意级别分类跳转到商品列表页
**GIVEN** 悬浮面板显示中，用户看到感兴趣的分类

**WHEN** 用户点击一级、二级或三级分类

**THEN** 系统 SHALL：
1. 隐藏悬浮面板
2. 跳转到 `/category/{categoryId}` 页面
3. 显示该分类下的商品列表
4. 顶部显示面包屑导航

#### Scenario: 鼠标移出后自动隐藏悬浮面板
**GIVEN** 悬浮面板正在显示

**WHEN** 用户将鼠标移出分类栏和悬浮面板区域

**THEN** 系统 SHALL 在延迟200ms后自动隐藏悬浮面板（避免误触导致的闪烁）

---

### Requirement: 首页分类导航样式一致性
首页分类导航 SHALL 保持现有的视觉设计风格，只替换数据源和添加悬停交互。

#### Scenario: 保持原有分类项样式
**GIVEN** 现有首页分类栏的样式：
- 宽度：200px
- 高度：400px
- 分类项高度：均匀分配（flex:1）
- 字体大小：14px
- 颜色：#303133
- 悬停效果：渐变背景 + 左边框高亮

**WHEN** 使用 `CategoryHoverNav` 组件替换硬编码分类

**THEN** 新组件 SHALL 保持相同的样式属性

#### Scenario: 悬浮面板样式匹配首页设计
**GIVEN** 首页设计风格：现代化、毛玻璃效果、橙色主题色（#ff6a00）

**WHEN** 显示分类悬浮面板

**THEN** 面板样式 SHALL 包含：
- 背景：白色半透明（rgba(255, 255, 255, 0.95)）
- 阴影：0 4px 20px rgba(0, 0, 0, 0.15)
- 圆角：8px
- 高亮色：#ff6a00（与首页主题一致）
- 字体：清晰易读，与首页一致

---

### Requirement: 分类数据源迁移
首页分类 SHALL 从数据库动态加载，替换现有的硬编码字符串数组。

#### Scenario: 移除硬编码分类数据
**GIVEN** 现有代码包含硬编码分类：
```javascript
const categories = ref([
  '电脑配件办公文具',
  '工业品商业农业定制',
  // ...
])
```

**WHEN** 实施分类系统优化

**THEN** 系统 SHALL：
1. 删除硬编码的 `categories` 数组
2. 通过 `getCategoryTree()` API 从数据库加载分类
3. 使用 `CategoryHoverNav` 组件渲染

#### Scenario: 数据库分类与硬编码分类的映射
**GIVEN** 数据库 V10 迁移脚本预置的分类：
- 电子产品、家用电器、服装服饰、食品饮料
- 美妆护肤、家居生活、母婴用品、运动户外

**WHEN** 首页加载分类导航

**THEN** 系统 SHALL：
- 显示数据库中的一级分类（可能数量与硬编码不同）
- 支持管理员通过后台管理界面添加/修改分类
- 首页自动同步最新的分类数据

---

### Requirement: 响应式适配
分类导航 SHALL 在不同屏幕尺寸下保持良好的用户体验。

#### Scenario: 移动端隐藏悬停交互
**GIVEN** 用户使用移动设备访问（屏幕宽度 <= 768px）

**WHEN** 首页加载

**THEN** 系统 SHALL：
- 保持现有的移动端行为（隐藏分类栏）
- 或者显示简化版分类（点击展开而非悬停）

#### Scenario: 平板端保持悬停功能
**GIVEN** 用户使用平板设备访问（屏幕宽度 768px - 1024px）

**WHEN** 首页加载

**THEN** 系统 SHALL 保持完整的悬停分类导航功能

---

## MODIFIED Requirements

### Requirement: 首页组件代码结构
`mall-frontend/src/pages/home.vue` SHALL 移除硬编码分类，使用 `CategoryHoverNav` 组件。

#### Scenario: 组件导入和替换
**GIVEN** 现有代码：
```vue
<div class="category-nav">
  <div v-for="(cat, index) in categories" :key="index">
    {{ cat }}
  </div>
</div>
```

**WHEN** 实施分类系统优化

**THEN** 代码 SHALL 变更为：
```vue
<script setup>
import CategoryHoverNav from '@/components/CategoryHoverNav.vue'
</script>

<template>
  <div class="category-nav">
    <CategoryHoverNav mode="navigation" @select="handleCategorySelect" />
  </div>
</template>
```

---

## 实施说明

### 关键文件修改

**1. mall-frontend/src/pages/home.vue**

**移除内容**：
```javascript
// 第337-347行：删除硬编码分类数组
const categories = ref([
  '电脑配件办公文具',
  '工业品商业农业定制',
  // ...
])

// 第349-353行：删除旧的点击处理
const handleCategoryClick = (category) => {
  ElMessage.info(`点击了分类: ${category}`)
}
```

**新增内容**：
```javascript
// 导入组件
import CategoryHoverNav from '@/components/CategoryHoverNav.vue'

// 新的分类选择处理
const handleCategorySelect = (category) => {
  router.push(`/category/${category.id}`)
}
```

**2. mall-frontend/src/components/CategoryHoverNav.vue**

可能需要微调：
- 悬停面板定位逻辑（确保在分类栏右侧显示）
- 延迟隐藏计时器（200ms）
- 样式穿透以匹配首页设计

### 样式调整要点

```css
/* 在 home.vue 的 <style scoped> 中添加 */

/* CategoryHoverNav 容器占满分类栏 */
.category-nav :deep(.category-hover-nav) {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 分类项均匀分布 */
.category-nav :deep(.level1-categories) {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.category-nav :deep(.category-item) {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 14px;
  color: #303133;
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
}

/* 悬停高亮效果 */
.category-nav :deep(.category-item:hover) {
  background: linear-gradient(90deg, #fff5f0 0%, #fff 100%);
  color: #ff6a00;
  border-left-color: #ff6a00;
}

/* 悬浮面板定位 */
.category-nav :deep(.category-float-panel) {
  position: fixed;
  left: calc(200px + 5px); /* 分类栏宽度 + 间距 */
  top: 50%; /* 首页中计算实际位置 */
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  max-height: 400px;
  overflow-y: auto;
  z-index: 1000;
}
```

### 测试检查清单

- [ ] 首页加载后，左侧显示数据库中的一级分类
- [ ] 鼠标悬停"电子产品"，右侧弹出面板显示二级分类
- [ ] 鼠标在二级分类间移动，左侧列表高亮跟随
- [ ] 鼠标悬停"手机"，右侧面板显示三级分类网格
- [ ] 点击"智能手机"，跳转到分类商品页
- [ ] 面包屑显示：首页 > 电子产品 > 手机 > 智能手机
- [ ] 商品列表只显示"智能手机"分类下的商品
- [ ] 鼠标移出分类区域，面板延迟200ms后消失
- [ ] 移动端（<=768px）分类栏正确隐藏
