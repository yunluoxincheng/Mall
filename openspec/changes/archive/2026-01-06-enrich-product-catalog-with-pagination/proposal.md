# Change: 丰富商品目录数据并实现主页分页

## Why

当前系统存在两个问题：

1. **商品数据不足且ID冲突**：test-data.sql 中只有约50件商品数据，且分类ID与新的分类表结构（V10迁移脚本）不匹配，导致商品分类关联错误。

2. **主页商品加载不完整**：主页只加载12个商品（pageSize=12），用户无法查看所有商品，影响购物体验。

3. **数据来源混乱**：test-data.sql 不在 Flyway 管理范围内，可能导致版本管理混乱。

## What Changes

### 1. 清理旧数据
- **删除** `mall-backend/src/main/resources/db/migration/test-data.sql`
- **删除** V10 和 V11 迁移脚本（将由 V12 完全替代）

### 2. 创建 V12 迁移脚本（完整重建）
- **清空现有数据**：DELETE FROM product; DELETE FROM category;
- **重写完整的商品分类数据**，采用真实电商分类结构，**ID从1开始**
- 一级分类：12个一级分类（ID 1-12）
- 二级分类：每个一级分类下5-8个二级分类（ID使用紧凑编号）
- 三级分类：主要二级分类下包含3-5个三级分类（ID使用紧凑编号）
- 插入200件商品数据，**商品ID从1开始**
- 使用真实品牌和合理的商品名称、价格

### 3. 实现主页商品分页加载
- 修改 `mall-frontend/src/pages/home.vue` 中的 `loadProducts` 函数
- 添加分页组件（Element Plus Pagination）
- 支持页码切换和每页显示数量调整
- 保持分类筛选功能与分页功能兼容

### 4. 更新 API 文档
- 在 `mall-backend/docs/API.md` 中记录商品分页查询的完整参数说明

## Impact

- **Affected specs**: 新增 `homepage-product-display` 能力规范
- **Affected code**:
  - 删除: `mall-backend/src/main/resources/db/migration/test-data.sql`
  - 删除: `mall-backend/src/main/resources/db/migration/V10__Insert_default_category_data.sql`
  - 删除: `mall-backend/src/main/resources/db/migration/V11__Fix_product_category_ids.sql`
  - 新增: `mall-backend/src/main/resources/db/migration/V12__Rebuild_category_and_product_data.sql`
  - 修改: `mall-frontend/src/pages/home.vue` (分页功能)
  - 修改: `mall-backend/docs/API.md` (API 文档更新)

## Breaking Changes

**数据破坏性变更**：V12 迁移脚本会清空所有现有分类和商品数据，然后重新插入。这是有意为之，为了：
1. 消除分类ID冲突
2. 建立从1开始的连续、清晰的分类和商品ID体系
3. 确保数据来源唯一（Flyway 管理的迁移脚本）

**回滚策略**：如需恢复旧数据，请在执行 V12 前备份数据库。
