# Change: 丰富商品目录数据并实现主页分页

## Why

当前系统存在两个问题：

1. **商品数据不足**：test-data.sql 中只有约50件商品数据，且分类ID与新的分类表结构（V10迁移脚本）不匹配，导致商品分类关联错误。

2. **主页商品加载不完整**：主页只加载12个商品（pageSize=12），用户无法查看所有商品，影响购物体验。

## What Changes

### 1. 创建 V12 迁移脚本
- 重写完整的商品分类数据，采用真实电商分类结构
- 一级分类：增加图书文娱、汽车用品等，达到10-12个一级分类
- 二级分类：每个一级分类下5-8个二级分类
- 三级分类：主要二级分类下包含3-5个三级分类
- 插入1000件商品数据，关联正确的分类ID
- 使用真实品牌和合理的商品名称、价格

### 2. 实现主页商品分页加载
- 修改 `mall-frontend/src/pages/home.vue` 中的 `loadProducts` 函数
- 添加分页组件（Element Plus Pagination）
- 支持页码切换和每页显示数量调整
- 保持分类筛选功能与分页功能兼容

### 3. 更新 API 文档
- 在 `mall-backend/docs/API.md` 中记录商品分页查询的完整参数说明

## Impact

- **Affected specs**: 新增 `homepage-product-display` 能力规范
- **Affected code**:
  - 新增: `mall-backend/src/main/resources/db/migration/V12__Insert_comprehensive_product_data.sql`
  - 修改: `mall-frontend/src/pages/home.vue` (分页功能)
  - 修改: `mall-backend/docs/API.md` (API 文档更新)

## Breaking Changes

无破坏性变更。V12 迁移脚本使用 `ON DUPLICATE KEY UPDATE` 确保可重复执行。
