# 提案：完善优惠券系统

## 问题概述

当前优惠券系统存在以下问题：

1. **个人中心无法跳转至优惠券页面**：个人中心(Profile.vue)中点击"优惠券"资产项时只显示提示信息，没有实际跳转
2. **无法获取优惠券**：优惠券中心页面可能存在API调用或数据处理问题
3. **后台管理系统缺少优惠券管理功能**：管理员无法在后台创建和管理优惠券模板

## 当前实现分析

### 前端现状

1. **个人中心跳转问题** (`Profile.vue:532-536`)
   - `goToCoupons` 函数仅显示 `ElMessage` 提示
   - 注释掉的 `router.push('/user/coupons')` 表明原本计划跳转
   - 优惠券中心路由为 `/coupon-center`，未在个人中心接入

2. **优惠券中心页面** (`CouponCenter.vue`)
   - 已实现可领取优惠券和我的优惠券两个标签页
   - API调用：`getCouponTemplates`, `receiveCoupon`, `getMyCoupons`
   - 页面功能完整，但可能存在数据获取问题

3. **后台管理系统** (`AdminDashboard.vue`)
   - 当前菜单只有：订单管理、积分兑换管理、用户管理
   - 缺少优惠券管理入口

### 后端现状

1. **用户端API** (`CouponController.java`)
   - `GET /api/coupon/templates` - 获取可领取优惠券列表
   - `POST /api/coupon/receive/{templateId}` - 领取优惠券
   - `GET /api/coupon/my` - 查看我的优惠券
   - `GET /api/coupon/available` - 获取可用优惠券（下单时）
   - `POST /api/coupon/calculate` - 计算优惠金额

2. **管理端API** (`CouponAdminController.java`)
   - 已实现完整的优惠券模板管理接口
   - `POST/PUT /api/admin/coupon/template` - 创建/更新优惠券模板
   - `PUT /api/admin/coupon/template/{id}/status` - 上下架
   - `DELETE /api/admin/coupon/template/{id}` - 删除模板
   - `GET /api/admin/coupon/templates` - 查询模板列表
   - `GET /api/admin/coupon/statistics` - 统计数据
   - `GET /api/admin/coupon/usage-logs` - 使用记录

3. **数据库设计** (`V5__Add_coupon_tables.sql`)
   - `coupon_template` - 优惠券模板表
   - `user_coupon` - 用户优惠券表
   - `coupon_usage_log` - 使用记录表
   - 测试数据已插入

## 解决方案

### 1. 修复个人中心跳转

**文件**: `mall-frontend/src/pages/Profile.vue`

- 修改 `goToCoupons` 函数，从显示消息改为跳转到 `/coupon-center`
- 可选：显示优惠券数量统计

### 2. 诊断并修复优惠券获取问题

需要检查：
- API调用是否正确（检查 `/api/manager.js` 中的优惠券相关API）
- 认证token是否正确传递
- 后端返回数据格式是否匹配前端预期
- 优惠券模板的初始数据是否存在

### 3. 添加后台优惠券管理功能

**新增文件**: `mall-frontend/src/pages/admin/CouponManagement.vue`

功能包括：
- 优惠券模板列表（分页、搜索、筛选）
- 创建/编辑优惠券模板对话框
- 上下架操作
- 查看使用统计
- 查看使用记录

**修改文件**: `mall-frontend/src/pages/admin/AdminDashboard.vue`

- 添加"优惠券管理"菜单项
- 实现优惠券管理页面内容区域

### 4. 补充前端API函数

**文件**: `mall-frontend/src/api/manager.js`

需要添加管理端优惠券API：
- `getCouponTemplatesAdmin` - 获取优惠券模板列表（管理端）
- `createCouponTemplate` - 创建优惠券模板
- `updateCouponTemplate` - 更新优惠券模板
- `updateCouponTemplateStatus` - 更新上下架状态
- `deleteCouponTemplate` - 删除优惠券模板
- `getCouponStatistics` - 获取统计数据
- `getCouponUsageLogs` - 获取使用记录

## 预期成果

1. 用户可以从个人中心直接跳转到优惠券中心
2. 用户可以正常领取和查看优惠券
3. 管理员可以在后台管理优惠券模板，包括创建、编辑、上下架、删除等操作
4. 管理员可以查看优惠券统计数据和使用记录

## 相关文件

### 前端
- `mall-frontend/src/pages/Profile.vue`
- `mall-frontend/src/pages/CouponCenter.vue`
- `mall-frontend/src/pages/admin/AdminDashboard.vue`
- `mall-frontend/src/api/manager.js`
- `mall-frontend/src/router/index.js`

### 后端
- `mall-backend/src/main/java/org/ruikun/controller/CouponController.java`
- `mall-backend/src/main/java/org/ruikun/controller/admin/CouponAdminController.java`
- `mall-backend/src/main/java/org/ruikun/service/impl/CouponServiceImpl.java`
- `mall-backend/docs/API.md`

## 风险评估

- **低风险**：个人中心跳转修复，仅修改路由跳转逻辑
- **中风险**：后台优惠券管理页面，涉及新建页面和多个API调用
- **需要测试**：优惠券获取问题需要调试确认根本原因
