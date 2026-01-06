# Change: 完善优惠券系统，实现结算时使用优惠券功能

## Why

当前系统虽然后端已经实现了优惠券的基础功能（优惠券模板管理、领取、查看等），但在订单结算环节缺少用户友好的优惠券选择和预览功能。用户无法在结算页面查看可用优惠券、选择使用优惠券并预览优惠金额，导致优惠券功能实际使用体验不完整。此提案旨在完善结算页面的优惠券功能，让用户能够方便地使用优惠券享受优惠。

## What Changes

- **新增前端结算页面优惠券选择功能**
  - 在结算页面添加优惠券选择区域（位于收货地址之后、商品清单之前）
  - 显示当前用户可用的优惠券列表（基于订单金额筛选）
  - 支持用户选择或不使用优惠券
  - 实时显示选中优惠券的优惠金额和最终应付金额

- **完善后端优惠券使用限制验证**
  - 添加前端需要的可用优惠券查询 API（已有，需确认返回格式）
  - 添加优惠券预计算 API（已有 `calculateDiscount`，需确认接口暴露）
  - 完善订单创建时的优惠券使用验证逻辑

- **UI/UX 优化**
  - 优惠券卡片展示：名称、类型、优惠金额/折扣比例、使用门槛、有效期
  - 不可用优惠券提示：金额不足、已过期、不可用等状态标识
  - 选择状态高亮显示
  - 优惠金额明细展示

- **非功能性改动**
  - 每笔订单只允许使用一张优惠券
  - 暂不支持商品类别限制（后续可扩展）
  - 暂不支持排除商品功能（后续可扩展）

## Impact

- **Affected specs**:
  - **新增**: `checkout-coupon-usage` - 结算时优惠券使用功能规格

- **Affected code**:
  - **前端**:
    - `mall-frontend/src/pages/Checkout.vue` - 添加优惠券选择组件和逻辑
    - `mall-frontend/src/api/manager.js` - 可能需要添加或确认优惠券相关 API 函数
  - **后端**:
    - `mall-backend/src/main/java/org/ruikun/controller/CouponController.java` - 确认是否需要新增接口
    - `mall-backend/src/main/java/org/ruikun/service/impl/OrderServiceImpl.java` - 确认订单创建时优惠券验证逻辑
    - `mall-backend/docs/API.md` - 更新 API 文档

- **Database**: 无需变更（现有表结构已支持）
- **Breaking changes**: 无
- **Dependencies**: 无新增依赖
