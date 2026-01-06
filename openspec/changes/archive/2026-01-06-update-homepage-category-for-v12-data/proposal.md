# Change: 更新首页分类模块以适配V12分类数据

## Why
V12 迁移脚本重建了分类和商品数据，建立了完整的12个一级分类体系。需要确认首页分类导航组件能够正确显示新的分类数据，并评估是否需要调整布局以适应新的分类结构。

## What Changes
- 验证 CategoryHoverNav 组件与 V12 新分类数据的兼容性
- 评估首页分类栏布局是否需要调整以支持 12 个一级分类
- 如有需要，优化分类导航组件的显示效果

## Impact
- Affected specs: `homepage-product-display`
- Affected code:
  - `mall-frontend/src/components/CategoryHoverNav.vue`
  - `mall-frontend/src/pages/home.vue`
