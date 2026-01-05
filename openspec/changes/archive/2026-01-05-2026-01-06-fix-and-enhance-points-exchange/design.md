# 设计文档：积分兑换功能修复和完善

## 问题分析

### 1. API 端点不匹配问题

**现状**：
- 前端 `getPointsExchangeProducts` 调用 `/points/exchange/products`
- 后端控制器映射：`@GetMapping("/products")` 在 `/api/points/exchange` 下
- 实际路径应为：`GET /api/points/exchange/products`

**解决方案**：API 路径正确，问题在于后端返回数据结构

### 2. 数据结构不匹配问题

**现状**：
- 后端 `getAvailableProducts` 返回 `List<PointsProductVO>`
- 前端期望分页响应：`{ data: { records: [], total: 0 } }`

**解决方案**：
- 选项 A：修改后端返回分页结构
- 选项 B：修改前端适配列表结构

**选择**：选项 A - 修改后端返回分页结构，因为：
- 更符合 RESTful API 设计规范
- 前端已有分页组件，保持一致性
- 其他类似接口都是分页结构

### 3. VO 字段缺失问题

**现状**：
- 数据库表 `points_product` 有 `product_type` 字段
- 实体 `PointsProduct` 有 `productType` 字段
- 但 `PointsProductVO` 缺少此字段

**解决方案**：在 `PointsProductVO` 添加 `productType` 字段

### 4. 收货信息校验问题

**现状**：
- `PointsExchangeDTO` 中收货信息字段都是 `@NotBlank`
- 优惠券兑换不需要收货信息

**解决方案**：
- 将收货信息字段改为非必填
- 在 Service 层根据商品类型进行条件校验

## 技术方案

### 后端修改

#### 1. PointsProductVO 添加字段

```java
/**
 * 商品类型 1-实物商品 2-优惠券
 */
private Integer productType;
```

#### 2. PointsExchangeDTO 放宽校验

```java
// 移除 @NotBlank，改为可选字段
private String receiverName;
private String receiverPhone;
private String receiverAddress;
```

#### 3. Service 层条件校验

```java
// 仅实物商品需要收货信息
if (productType == 1) {
    if (StringUtils.isBlank(exchangeDTO.getReceiverName())) {
        throw new BusinessException(ResponseCode.VALIDATION_ERROR, "收货人姓名不能为空");
    }
    // ... 其他字段校验
}
```

#### 4. 添加分页支持

修改 `getAvailableProducts` 方法签名和实现，返回分页数据。

### 前端修改

#### 1. 适配后端数据结构

前端已有正确的分页处理逻辑，无需修改。

#### 2. 创建兑换记录页面

新增 `PointsExchangeRecords.vue` 页面，展示用户的积分兑换历史。

### 数据流

```
用户浏览积分商品
    ↓
GET /api/points/exchange/products
    ↓
返回分页的商品列表（包含 productType）
    ↓
用户点击兑换
    ↓
判断商品类型
    ├─ 实物商品：弹窗填写收货信息
    └─ 优惠券：直接确认
    ↓
POST /api/points/exchange/exchange
    ↓
返回兑换单号
    ↓
更新用户积分，扣减库存
```

## 测试计划

1. **浏览商品列表**：验证分页、筛选功能
2. **兑换实物商品**：验证收货信息表单、积分扣除
3. **兑换优惠券**：验证直接兑换、优惠券发放
4. **查看兑换记录**：验证分页、状态显示
5. **边界条件**：积分不足、库存不足、商品下架
