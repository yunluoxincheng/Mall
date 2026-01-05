# 任务清单：完善优惠券系统

## Phase 1: 修复个人中心跳转

- [x] **T1.1** 修改 `Profile.vue` 中的 `goToCoupons` 函数
  - 将 `ElMessage.info('跳转到优惠券页面')` 改为 `router.push('/coupon-center')`
  - 可选：添加优惠券数量显示（调用API获取用户优惠券数量）

- [x] **T1.2** 测试个人中心跳转
  - 确认从个人中心点击优惠券可以正常跳转
  - 确认路由配置正确

## Phase 2: 诊断并修复优惠券获取问题

- [x] **T2.1** 检查前端API调用
  - 验证 `getCouponTemplates` 函数实现
  - 验证 `receiveCoupon` 函数实现
  - 验证 `getMyCoupons` 函数实现

- [x] **T2.2** 检查后端API响应
  - 测试 `GET /api/coupon/templates` 接口
  - 测试 `POST /api/coupon/receive/{templateId}` 接口
  - 测试 `GET /api/coupon/my` 接口

- [x] **T2.3** 修复发现的问题
  - 修复了 `CouponCenter.vue` 中数据结构不匹配问题
  - 后端返回的是 `List<CouponTemplateVO>`，不是分页数据

## Phase 3: 添加后台优惠券管理API函数

- [x] **T3.1** 在 `api/manager.js` 中添加优惠券管理API
  - `getCouponTemplatesAdmin(params)` - 获取优惠券模板列表
  - `getCouponTemplateDetail(id)` - 获取优惠券模板详情
  - `createCouponTemplate(data)` - 创建优惠券模板
  - `updateCouponTemplate(data)` - 更新优惠券模板
  - `updateCouponTemplateStatus(id, status)` - 更新上下架状态
  - `deleteCouponTemplate(id)` - 删除优惠券模板
  - `getCouponStatistics(templateId?)` - 获取统计数据
  - `getCouponUsageLogs(params)` - 获取使用记录

## Phase 4: 集成优惠券管理到后台管理面板

- [x] **T4.1** 在 `AdminDashboard.vue` 中集成优惠券管理
  - 添加左侧菜单项"优惠券管理"
  - 添加优惠券管理内容区域（列表、搜索、筛选）
  - 添加统计卡片区域
  - 添加创建/编辑对话框
  - 添加使用记录对话框
  - 实现所有操作功能（创建、编辑、上下架、删除）

## Phase 5: 集成到后台管理面板

- [x] **T5.1** 修改 `AdminDashboard.vue`
  - 在左侧菜单添加"优惠券管理"菜单项
  - 添加 `activeMenu === 'coupons'` 内容区域

- [x] **T5.2** 添加路由配置（如需要）
  - 确认 `/admin/dashboard` 路由可以正确显示优惠券管理

## Phase 6: 更新API文档

- [x] **T6.1** 更新 `mall-backend/docs/API.md`
  - 确保所有优惠券API都有文档说明
  - 确保请求/响应示例正确

## Phase 7: 测试

- [ ] **T7.1** 前端功能测试
  - 测试个人中心跳转
  - 测试优惠券领取
  - 测试我的优惠券查看

- [ ] **T7.2** 后台管理功能测试
  - 测试创建优惠券模板
  - 测试编辑优惠券模板
  - 测试上下架操作
  - 测试删除操作
  - 测试统计数据查看
  - 测试使用记录查看

- [ ] **T7.3** 集成测试
  - 完整流程测试：管理员创建优惠券 -> 用户领取 -> 用户使用 -> 管理员查看统计

## 依赖关系

- T1.x 可以独立完成
- T2.x 需要后端服务运行
- T3.x 可以与 T4.x 并行
- T4.x 需要等 T3.x 完成API函数
- T5.x 需要等 T4.x 完成页面
- T6.x 可以在任何时间进行
- T7.x 需要所有其他任务完成

## 估计任务数

总计：~25 个具体任务
