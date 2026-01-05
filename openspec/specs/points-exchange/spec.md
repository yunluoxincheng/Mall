# 积分兑换功能规格

## Requirements

### Requirement: 用户可以分页浏览可兑换的积分商品

系统 SHALL 提供分页接口供用户浏览所有可兑换的积分商品列表。

#### Scenario: 用户浏览积分商品列表

**Given** 用户已登录
**When** 用户访问积分兑换页面
**Then** 系统应返回分页的积分商品列表，包含：
- 商品 ID、名称、描述、图片
- 所需积分
- 库存数量
- 商品类型（1-实物商品，2-优惠券）
- 是否可兑换（根据用户积分判断）

#### Scenario: 用户筛选积分商品

**Given** 用户已登录且在积分兑换页面
**When** 用户选择商品类型或排序方式
**Then** 系统应根据筛选条件返回相应的商品列表

---

### Requirement: 用户可以使用积分兑换实物商品

用户 SHALL 可以使用积分兑换实物商品，需要填写收货信息。

#### Scenario: 成功兑换实物商品

**Given** 用户已登录且有足够积分
**And** 实物商品有库存
**When** 用户点击兑换并填写收货信息
- 收货人姓名
- 联系电话
- 收货地址
- 备注（可选）
**Then** 系统应：
1. 扣除用户相应的积分
2. 扣减商品库存
3. 创建兑换记录（待发货状态）
4. 返回兑换单号

#### Scenario: 积分不足无法兑换

**Given** 用户已登录但积分不足
**When** 用户尝试兑换商品
**Then** 系统应提示"积分不足"

#### Scenario: 实物商品收货信息校验

**Given** 用户兑换实物商品
**When** 用户提交兑换请求
**Then** 系统应校验：
- 收货人姓名不能为空
- 联系电话不能为空
- 收货地址不能为空

---

### Requirement: 用户可以使用积分兑换优惠券

用户 SHALL 可以使用积分兑换优惠券，无需填写收货信息。

#### Scenario: 成功兑换优惠券

**Given** 用户已登录且有足够积分
**And** 优惠券商品有库存
**When** 用户确认兑换优惠券
**Then** 系统应：
1. 扣除用户相应的积分
2. 扣减商品库存
3. 向用户发放优惠券
4. 返回优惠券编号

#### Scenario: 优惠券兑换无需收货信息

**Given** 用户兑换优惠券类型的商品
**When** 用户提交兑换请求
**Then** 系统不应要求填写收货信息

---

### Requirement: 用户可以查看积分兑换记录

用户 SHALL 能够查看自己的积分兑换历史记录，包括实物商品和优惠券。

#### Scenario: 查看积分兑换记录列表

**Given** 用户已登录
**When** 用户访问兑换记录页面
**Then** 系统应返回分页的兑换记录列表，包含：
- 兑换时间
- 商品名称
- 使用积分
- 兑换状态（待发货/已发货/已完成）
- 兑换单号

#### Scenario: 查看兑换记录详情

**Given** 用户已登录
**And** 用户有兑换记录
**When** 用户点击某条记录查看详情
**Then** 系统应显示完整的兑换信息：
- 商品信息
- 收货信息（实物商品）
- 兑换状态和进度

---

## Data Models

### PointsProductVO

积分商品视图对象，包含以下字段：

| 字段 | 类型 | 必填 | 描述 |
|------|------|------|------|
| id | Long | 是 | 商品 ID |
| productName | String | 是 | 商品名称 |
| description | String | 否 | 商品描述 |
| productImage | String | 否 | 商品图片 URL |
| pointsRequired | Integer | 是 | 所需积分 |
| stock | Integer | 是 | 库存数量 |
| productType | Integer | 是 | 商品类型（1-实物商品，2-优惠券） |

### PointsExchangeDTO

积分兑换请求对象，包含以下字段：

| 字段 | 类型 | 必填 | 描述 |
|------|------|------|------|
| productId | Long | 是 | 商品 ID |
| receiverName | String | 条件 | 收货人姓名（实物商品必填） |
| receiverPhone | String | 条件 | 联系电话（实物商品必填） |
| receiverAddress | String | 条件 | 收货地址（实物商品必填） |
| remark | String | 否 | 备注 |

---

## API Endpoints

### GET /api/points/exchange/products

获取可兑换的积分商品列表（分页）。

**请求参数**：
- pageNum: 页码（默认 1）
- pageSize: 每页数量（默认 10）
- productType: 商品类型（可选）

**响应**：`PageResult<PointsProductVO>`

### POST /api/points/exchange

使用积分兑换商品。

**请求体**：`PointsExchangeDTO`

**响应**：兑换单号

### GET /api/points/exchange/records

获取用户的积分兑换记录（分页）。

**请求参数**：
- pageNum: 页码（默认 1）
- pageSize: 每页数量（默认 10）
- status: 兑换状态（可选）

**响应**：`PageResult<PointsExchangeRecordVO>`
