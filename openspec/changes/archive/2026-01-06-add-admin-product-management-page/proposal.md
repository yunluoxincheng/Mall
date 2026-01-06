# Proposal: 添加后台商品管理页面

## Metadata
- **Change ID**: `add-admin-product-management-page`
- **Status**: Proposed
- **Created**: 2025-01-07
- **Author**: Claude
- **Related Issues**: N/A

## Problem Statement

当前系统虽然已经具备完整的后端商品管理 API (`/api/admin/products`)，但缺少前端管理界面。管理员无法通过可视化的界面来管理商品，需要直接操作数据库或调用 API，这大大降低了管理效率。

现有的商品管理需求包括：
- 查看商品列表（分页、搜索、筛选）
- 编辑商品信息（价格、描述、图片、库存等）
- 上传和管理商品图片
- 管理商品上架/下架状态

## Proposed Solution

### Scope
本变更专注于为管理员提供完整的前端商品管理界面，包括：

1. **商品列表页面** (`/admin/products`)
   - 分页展示商品列表
   - 支持按商品名称搜索
   - 支持按分类筛选
   - 支持按状态筛选（上架/下架）
   - 显示商品关键信息：名称、价格、库存、销量、分类、状态

2. **商品编辑/新增页面** (`/admin/products/edit` 和 `/admin/products/new`)
   - 表单编辑所有商品字段
   - 商品名称（必填）
   - 商品副标题
   - 商品描述（富文本或长文本）
   - 原价和售价
   - 库存数量
   - 商品分类选择
   - 品牌
   - 商品主图上传
   - 商品多图上传
   - 商品状态（上架/下架）

3. **图片上传集成**
   - 复用现有的图片上传 API (`/api/upload/image` 和 `/api/upload/images`)
   - 支持图片预览
   - 支持删除已上传图片

4. **路由和导航**
   - 在后台管理仪表板添加商品管理入口
   - 配置路由守卫确保仅管理员可访问

### Excluded from Scope
- 商品规格管理（SKU）
- 商品库存预警
- 商品批量导入导出
- 商品数据统计报表

## Technical Approach

### Frontend Implementation

#### 1. 新增页面组件
- `ProductManagement.vue` - 商品列表页
- `ProductForm.vue` - 商品编辑/新增表单组件

#### 2. API 客户端
在 `mall-frontend/src/api/manager.js` 中添加商品管理相关 API 调用：
- `getProductList(params)` - 分页查询商品
- `getProductDetail(id)` - 获取商品详情
- `createProduct(data)` - 新增商品
- `updateProduct(id, data)` - 更新商品
- `deleteProduct(id)` - 删除商品
- `updateProductStatus(id, status)` - 更新商品状态
- `updateProductStock(id, stock)` - 更新商品库存
- `uploadImage(file)` - 上传单张图片
- `uploadImages(files)` - 上传多张图片
- `deleteImage(path)` - 删除图片

#### 3. 路由配置
在 `mall-frontend/src/router/index.js` 中添加：
```javascript
{
    path: "/admin/products",
    name: "admin-products",
    component: () => import("@/pages/admin/ProductManagement.vue"),
    meta: { title: "商品管理" }
},
{
    path: "/admin/products/new",
    name: "admin-product-new",
    component: () => import("@/pages/admin/ProductForm.vue"),
    meta: { title: "新增商品" }
},
{
    path: "/admin/products/edit/:id",
    name: "admin-product-edit",
    component: () => import("@/pages/admin/ProductForm.vue"),
    meta: { title: "编辑商品" }
}
```

#### 4. UI 设计
使用 Element Plus 组件：
- `el-table` - 商品列表展示
- `el-form` - 商品编辑表单
- `el-upload` - 图片上传
- `el-select` - 分类选择
- `el-input-number` - 价格和库存输入
- `el-switch` - 状态切换
- `el-dialog` - 确认对话框

### Backend Changes

后端 API 已完整实现，无需修改。现有 API 已覆盖所有需求：
- `GET /api/admin/products` - 分页查询
- `GET /api/admin/products/{id}` - 获取详情
- `POST /api/admin/products` - 新增商品
- `PUT /api/admin/products/{id}` - 更新商品
- `DELETE /api/admin/products/{id}` - 删除商品
- `PUT /api/admin/products/{id}/status` - 更新状态
- `PUT /api/admin/products/{id}/stock` - 更新库存
- `POST /api/upload/image` - 单图上传
- `POST /api/upload/images` - 多图上传
- `DELETE /api/upload/image` - 删除图片

## Success Criteria

1. 管理员可以通过 `/admin/products` 页面查看所有商品
2. 管理员可以通过搜索框按商品名称搜索
3. 管理员可以通过分类和状态筛选商品
4. 管理员可以新增商品，填写所有字段
5. 管理员可以编辑现有商品的所有字段
6. 管理员可以上传商品主图和多图
7. 管理员可以预览已上传的图片
8. 管理员可以删除已上传的图片
9. 管理员可以上架/下架商品
10. 管理员可以删除商品
11. 所有操作都有适当的错误提示和成功反馈

## Risks and Mitigations

| Risk | Impact | Mitigation |
|------|--------|------------|
| 图片上传失败导致数据不一致 | 中 | 前端验证图片格式和大小，上传失败时回滚图片列表 |
| 分类数据加载失败 | 低 | 使用现有的 CategorySelector 组件，已有错误处理 |
| 表单验证不完整 | 中 | 使用 Element Plus 表单验证，确保必填字段和数据格式 |
| 并发编辑冲突 | 低 | 后端使用乐观锁机制（update_time 自动更新） |

## Dependencies

- 现有的后端 API (`AdminProductController`)
- 现有的图片上传 API
- Element Plus UI 组件库
- Vue Router

## Migration/Deployment

无需数据库迁移或特殊部署步骤。只需：
1. 构建前端代码
2. 部署到服务器
3. 验证路由和功能

## Rollback Plan

如有问题，可通过以下方式回滚：
1. 从路由配置中移除新增的路由
2. 删除新增的页面组件文件
3. 从 API 客户端中移除新增的 API 函数

## References

- 后端 API 文档: `mall-backend/docs/API.md` (商品管理章节)
- 商品表结构: `mall-backend/src/main/resources/db/migration/V1__Create_initial_tables.sql`
- 现有后台页面参考: `mall-frontend/src/pages/admin/AdminDashboard.vue`, `OrderManagement.vue`
