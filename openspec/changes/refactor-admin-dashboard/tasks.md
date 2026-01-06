# 实施任务清单

## 概述
本文件列出了重构后台管理系统的具体实施任务，按优先级和依赖关系排序。

---

## 任务 1：创建用户管理页面
**优先级**: 高
**预计工作量**: 中等

### 步骤
1. 从 `AdminDashboard.vue` 中提取用户管理相关的模板代码（约 100-250 行）
2. 从 `AdminDashboard.vue` 中提取用户管理相关的 script 代码（约 300-500 行）
3. 从 `AdminDashboard.vue` 中提取用户管理相关的样式代码
4. 创建新文件 `src/pages/admin/UserManagement.vue`
5. 实现以下功能：
   - 用户列表展示（分页）
   - 用户搜索（用户名、昵称、电话）
   - 查看用户详情
   - 会员等级显示
6. 复用现有的 API 调用：`/admin/users`

### 验收标准
- [x] 页面能正常加载用户列表
- [x] 搜索功能正常工作
- [x] 用户详情对话框能正常显示
- [x] 样式与现有管理页面保持一致

---

## 任务 2：创建优惠券管理页面
**优先级**: 高
**预计工作量**: 高

### 步骤
1. 从 `AdminDashboard.vue` 中提取优惠券管理相关的模板代码（约 200-350 行）
2. 从 `AdminDashboard.vue` 中提取优惠券管理相关的 script 代码（约 500-700 行）
3. 从 `AdminDashboard.vue` 中提取优惠券管理相关的样式代码
4. 创建新文件 `src/pages/admin/CouponManagement.vue`
5. 实现以下功能：
   - 优惠券模板列表（分页）
   - 优惠券搜索（名称、类型、状态）
   - 创建/编辑优惠券对话框
   - 优惠券上架/下架
   - 删除优惠券
   - 查看优惠券使用记录
   - 优惠券统计数据展示
6. 复用现有的 API 调用

### 验收标准
- [x] 页面能正常加载优惠券列表
- [x] 创建/编辑优惠券功能正常
- [x] 优惠券统计数据正确显示
- [x] 使用记录对话框能正常显示
- [x] 样式与现有管理页面保持一致

---

## 任务 3：创建积分兑换管理页面
**优先级**: 中
**预计工作量**: 中等

### 步骤
1. 从 `AdminDashboard.vue` 中提取积分兑换管理相关的模板代码（约 100-250 行）
2. 从 `AdminDashboard.vue` 中提取积分兑换管理相关的 script 代码（约 200-400 行）
3. 从 `AdminDashboard.vue` 中提取积分兑换管理相关的样式代码
4. 创建新文件 `src/pages/admin/PointsExchangeManagement.vue`
5. 实现以下功能：
   - 积分兑换订单列表（分页）
   - 兑换订单搜索（兑换单号、用户ID、商品名称、状态）
   - 查看兑换订单详情
   - 兑换订单发货
   - 完成兑换订单
6. 复用现有的 API 调用：`/admin/points-exchange`

### 验收标准
- [x] 页面能正常加载兑换订单列表
- [x] 搜索功能正常工作
- [x] 发货和完成功能正常工作
- [x] 详情对话框能正常显示
- [x] 样式与现有管理页面保持一致

---

## 任务 4：更新路由配置
**优先级**: 高
**预计工作量**: 低

### 步骤
1. 在 `src/router/index.js` 中添加新的路由：
   ```javascript
   {
     path: "/admin/users",
     name: "admin-users",
     component: () => import("@/pages/admin/UserManagement.vue"),
     meta: { title: "用户管理" }
   },
   {
     path: "/admin/coupons",
     name: "admin-coupons",
     component: () => import("@/pages/admin/CouponManagement.vue"),
     meta: { title: "优惠券管理" }
   },
   {
     path: "/admin/points-exchange",
     name: "admin-points-exchange",
     component: () => import("@/pages/admin/PointsExchangeManagement.vue"),
     meta: { title: "积分兑换管理" }
   }
   ```
2. 修改 `/admin/dashboard` 路由，重定向到 `/admin/orders`

### 验收标准
- [x] 新路由能够正常访问
- [x] 旧的 dashboard 路由能够重定向
- [x] 路由守卫仍然正常工作（权限验证）

---

## 任务 5：更新个人中心页面
**优先级**: 高
**预计工作量**: 低

### 步骤
1. 修改 `src/pages/Profile.vue`
2. 在管理员模块中添加多个入口按钮：
   - 订单管理 -> `/admin/orders`
   - 商品管理 -> `/admin/products`
   - 用户管理 -> `/admin/users`
   - 优惠券管理 -> `/admin/coupons`
   - 积分兑换管理 -> `/admin/points-exchange`
3. 修改网格布局，从 `grid-template-columns: repeat(4, 1fr)` 改为 `grid-template-columns: repeat(5, 1fr)`
4. 为每个入口按钮添加合适的图标和描述

### 验收标准
- [x] 只有管理员用户才能看到这些入口
- [x] 每个按钮能正确跳转到对应的管理页面
- [x] 布局美观，与现有风格一致
- [x] 响应式布局正常工作

---

## 任务 6：抽取公共样式
**优先级**: 低
**预计工作量**: 低

### 步骤
1. 创建 `src/styles/admin-common.css` 文件
2. 将各管理页面共用的样式抽取到公共文件中：
   - `.admin-header` 相关样式
   - `.admin-header-content` 相关样式
   - 返回按钮样式
   - 卡片通用样式
3. 在各个管理组件中引入公共样式

### 验收标准
- [ ] 公共样式文件创建成功
- [ ] 各管理页面样式保持一致
- [ ] 代码重复减少

---

## 任务 7：标记 AdminDashboard 为废弃
**优先级**: 低
**预计工作量**: 低

### 步骤
1. 在 `AdminDashboard.vue` 文件顶部添加废弃注释：
   ```vue
   <!--
   @deprecated 此组件已废弃，请使用独立的管理页面：
   - OrderManagement.vue - 订单管理
   - ProductManagement.vue - 商品管理
   - UserManagement.vue - 用户管理
   - CouponManagement.vue - 优惠券管理
   - PointsExchangeManagement.vue - 积分兑换管理
   -->
   ```
2. 保留文件作为参考，但不推荐使用

### 验收标准
- [x] 废弃标记清晰明确
- [x] 文件保留但不再使用

---

## 任务 8：功能测试
**优先级**: 高
**预计工作量**: 中等

### 步骤
1. 测试用户管理页面：
   - 加载用户列表
   - 搜索用户
   - 查看用户详情
2. 测试优惠券管理页面：
   - 加载优惠券列表
   - 创建优惠券
   - 编辑优惠券
   - 上架/下架优惠券
   - 删除优惠券
   - 查看使用记录
3. 测试积分兑换管理页面：
   - 加载兑换订单列表
   - 搜索兑换订单
   - 查看订单详情
   - 发货
   - 完成订单
4. 测试路由跳转：
   - 从个人中心跳转到各个管理页面
   - 直接访问各个路由
5. 测试权限控制：
   - 未登录用户访问管理页面重定向到登录页
   - 普通用户（非管理员）不显示管理入口

### 验收标准
- [ ] 所有功能正常工作
- [ ] 无明显 bug
- [ ] 权限控制正确

---

## 并行工作
以下任务可以并行进行：
- 任务 1、2、3 可以同时进行（分别创建不同的管理页面）
- 任务 6 可以与任何其他任务并行进行

## 依赖关系
```
任务 4 (更新路由) → 任务 5 (更新个人中心)
任务 1、2、3 → 任务 8 (功能测试)
任务 4、5 → 任务 8 (功能测试)
```
