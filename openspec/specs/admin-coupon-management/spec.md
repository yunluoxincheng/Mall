# admin-coupon-management Specification

## Purpose
TBD - created by archiving change enhance-coupon-system. Update Purpose after archive.
## Requirements
### Requirement: 优惠券模板管理

系统 **MUST** 提供后台优惠券模板管理功能，允许管理员创建、编辑、删除和上下架优惠券模板。

#### Scenario: 创建优惠券模板

**Given** 管理员已登录后台管理系统
**When** 管理员填写优惠券表单并提交
**Then** 系统应当验证表单数据
**And** 验证通过后创建优惠券模板
**And** 返回模板ID

**表单验证规则**:
- 名称: 必填，1-100字符
- 类型: 必填，1=固定金额 2=百分比 3=新人专享 4=会员专属
- 优惠金额: 类型为1/3/4时必填，必须>0
- 折扣比例: 类型为2时必填，1-100之间
- 使用门槛: 必填，>=0
- 发行数量: 必填，>0
- 有效期: validDays 或 (startTime + endTime) 二选一

#### Scenario: 编辑优惠券模板

**Given** 优惠券模板已存在
**When** 管理员修改优惠券模板信息
**Then** 系统应当更新模板信息
**And** 模板已被领取的情况下只能修改名称和上下架状态

#### Scenario: 上下架优惠券

**Given** 优惠券模板已存在
**When** 管理员执行上下架操作
**Then** 系统应当更新模板状态
**And** 状态为0=下架，1=上架
**And** 下架的模板用户无法看到和领取

#### Scenario: 删除优惠券模板

**Given** 优惠券模板已存在
**And** 模板未被领取
**When** 管理员删除优惠券模板
**Then** 系统应当删除该模板
**And** 模板已被领取时不允许删除

### Requirement: 优惠券列表查询

系统 **MUST** 提供优惠券模板列表查询功能，支持分页、搜索和筛选。

#### Scenario: 分页查询优惠券模板

**Given** 管理员已登录后台管理系统
**When** 管理员访问优惠券管理页面
**Then** 系统应当显示优惠券模板列表
**And** 支持分页显示（默认每页10条）
**And** 显示模板ID、名称、类型、数量、状态等字段

#### Scenario: 按名称搜索优惠券

**Given** 优惠券管理页面已加载
**When** 管理员输入优惠券名称并搜索
**Then** 系统应当返回名称包含搜索词的优惠券模板
**And** 支持模糊匹配

#### Scenario: 按类型筛选优惠券

**Given** 优惠券管理页面已加载
**When** 管理员选择优惠券类型并筛选
**Then** 系统应当返回指定类型的优惠券模板
**And** 类型选项: 固定金额、百分比折扣、新人专享、会员专属

#### Scenario: 按状态筛选优惠券

**Given** 优惠券管理页面已加载
**When** 管理员选择状态并筛选
**Then** 系统应当返回指定状态的优惠券模板
**And** 状态选项: 上架、下架

### Requirement: 优惠券统计

系统 **SHALL** 提供优惠券统计数据，帮助管理员了解优惠券使用情况。

#### Scenario: 查看全局优惠券统计

**Given** 管理员已登录后台管理系统
**When** 管理员访问优惠券管理页面
**Then** 系统应当显示以下统计数据：
- 总模板数
- 总领取数
- 总使用数
- 领取率 = 已领取 / 总数量 * 100%
- 使用率 = 已使用 / 已领取 * 100%

#### Scenario: 查看单个模板统计

**Given** 优惠券模板已存在
**When** 管理员查看该模板详情
**Then** 系统应当显示该模板的详细统计数据：
- 已领取数量
- 已使用数量
- 剩余数量
- 领取率
- 使用率

### Requirement: 优惠券使用记录查询

系统 **MUST** 提供优惠券使用记录查询功能，方便管理员追溯优惠券使用情况。

#### Scenario: 查询优惠券使用记录

**Given** 管理员已登录后台管理系统
**When** 管理员访问使用记录页面
**Then** 系统应当显示优惠券使用记录列表
**And** 支持分页显示
**And** 显示以下字段：用户ID、优惠券名称、订单号、优惠金额、使用时间

#### Scenario: 按模板筛选使用记录

**Given** 使用记录页面已加载
**When** 管理员选择优惠券模板并筛选
**Then** 系统应当返回指定优惠券模板的使用记录

#### Scenario: 按用户筛选使用记录

**Given** 使用记录页面已加载
**When** 管理员输入用户ID并筛选
**Then** 系统应当返回指定用户的使用记录

### Requirement: 后台管理菜单集成

系统 **MUST** 在后台管理面板中集成优惠券管理入口。

#### Scenario: 显示优惠券管理菜单

**Given** 管理员已登录后台管理系统
**When** 管理员访问后台管理面板
**Then** 左侧菜单应当显示"优惠券管理"菜单项
**And** 菜单项包含图标和文字说明

#### Scenario: 点击优惠券管理菜单

**Given** 后台管理面板已加载
**When** 管理员点击"优惠券管理"菜单项
**Then** 右侧内容区域应当显示优惠券管理页面
**And** 页面标题为"优惠券管理"

### Requirement: 优惠券API函数

系统 **MUST** 提供完整的前端API函数，用于调用后端优惠券管理接口。

#### Scenario: 调用获取优惠券模板列表API

**Given** 前端需要获取优惠券模板列表
**When** 调用 `getCouponTemplatesAdmin(params)` 函数
**Then** 应当发送 GET 请求到 `/admin/coupon/templates`
**And** 请求参数包含：pageNum, pageSize, name, type, status
**And** 返回分页数据

#### Scenario: 调用创建优惠券模板API

**Given** 前端需要创建优惠券模板
**When** 调用 `createCouponTemplate(data)` 函数
**Then** 应当发送 POST 请求到 `/admin/coupon/template`
**And** 请求体包含优惠券模板数据
**And** 返回创建的模板ID

#### Scenario: 调用更新优惠券模板API

**Given** 前端需要更新优惠券模板
**When** 调用 `updateCouponTemplate(data)` 函数
**Then** 应当发送 PUT 请求到 `/admin/coupon/template`
**And** 请求体包含优惠券模板数据
**And** 更新成功返回成功消息

#### Scenario: 调用删除优惠券模板API

**Given** 前端需要删除优惠券模板
**When** 调用 `deleteCouponTemplate(id)` 函数
**Then** 应当发送 DELETE 请求到 `/admin/coupon/template/{id}`
**And** 删除成功返回成功消息

#### Scenario: 调用更新优惠券状态API

**Given** 前端需要更新优惠券上下架状态
**When** 调用 `updateCouponTemplateStatus(id, status)` 函数
**Then** 应当发送 PUT 请求到 `/admin/coupon/template/{id}/status`
**And** 请求参数包含：status (0=下架, 1=上架)
**And** 更新成功返回成功消息

#### Scenario: 调用获取优惠券统计API

**Given** 前端需要获取优惠券统计数据
**When** 调用 `getCouponStatistics(templateId?)` 函数
**Then** 应当发送 GET 请求到 `/admin/coupon/statistics`
**And** 可选参数 templateId 用于获取单个模板的统计
**And** 返回统计数据对象

#### Scenario: 调用获取优惠券使用记录API

**Given** 前端需要获取优惠券使用记录
**When** 调用 `getCouponUsageLogs(params)` 函数
**Then** 应当发送 GET 请求到 `/admin/coupon/usage-logs`
**And** 请求参数包含：pageNum, pageSize, templateId, userId
**And** 返回分页的使用记录数据

