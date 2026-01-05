# 提案：修复和完善积分兑换功能

## 背景

当前项目的前端已经有积分兑换功能的界面，但存在以下问题导致功能无法正常使用：

1. **API 端点不匹配**：前端调用的是后端管理员接口 `/api/admin/points-products`，但应该调用用户端接口 `/api/points/exchange/products`
2. **返回数据结构不匹配**：后端用户端接口返回的是列表，不是分页对象，但前端代码期望分页结构
3. **VO 对象缺少字段**：后端 `PointsProductVO` 缺少 `productType` 字段，导致前端无法判断商品类型
4. **优惠券兑换缺少收货信息校验调整**：后端 DTO 对所有商品都要求收货信息，但优惠券兑换不需要
5. **缺少兑换记录查询页面**：用户无法查看自己的积分兑换历史记录

## 目标

修复现有积分兑换功能的 bug，并完善功能使其完全可用。

## 变更概述

### 后端修改
1. **修改 `PointsProductVO`**：添加 `productType` 字段
2. **修改 `PointsExchangeDTO`**：将收货信息字段改为可选（仅实物商品需要）
3. **修改 `getAvailableProducts` 方法**：添加分页支持
4. **修改 `exchangeProduct` 方法**：调整收货信息校验逻辑

### 前端修改
1. **修改 API 调用**：使用正确的用户端接口
2. **修改数据解析**：适配后端返回的数据结构
3. **创建积分兑换记录页面**：添加 `/points-exchange-records` 路由和页面

## 受影响的组件

- `mall-backend/src/main/java/org/ruikun/vo/PointsProductVO.java`
- `mall-backend/src/main/java/org/ruikun/dto/PointsExchangeDTO.java`
- `mall-backend/src/main/java/org/ruikun/service/IPointsExchangeService.java`
- `mall-backend/src/main/java/org/ruikun/service/impl/PointsExchangeServiceImpl.java`
- `mall-backend/src/main/java/org/ruikun/controller/PointsExchangeController.java`
- `mall-frontend/src/api/manager.js`
- `mall-frontend/src/pages/PointsExchange.vue`
- `mall-frontend/src/pages/PointsExchangeRecords.vue` (新增)
- `mall-frontend/src/router/index.js`

## 用户价值

1. 用户可以正常浏览和使用积分兑换商品
2. 支持实物商品和优惠券两种兑换类型
3. 用户可以查看自己的积分兑换历史记录
4. 提供更好的用户体验

## 风险评估

- **低风险**：主要是 bug 修复和功能完善，不涉及核心业务逻辑变更
- **向后兼容**：修改仅限于用户端接口，不影响管理员后台

## 依赖关系

无外部依赖，后端优惠券功能已实现。
