# Capability: Modular Admin UI (模块化后台管理界面)

## ADDED Requirements

### Requirement: 分离的用户管理模块
系统 SHALL 提供独立的用户管理页面，将用户管理功能从 AdminDashboard 中分离出来。

#### Scenario: 管理员访问用户管理页面
**Given** 用户已登录且具有管理员权限（role = 1）
**When** 用户导航到 `/admin/users` 路由
**Then** 系统 SHALL 显示用户管理页面
**And** 页面 SHALL 包含用户列表、搜索表单和用户详情对话框

#### Scenario: 管理员搜索用户
**Given** 管理员在用户管理页面
**When** 管理员输入搜索条件（用户名、昵称或电话）并点击查询
**Then** 系统 SHALL 根据搜索条件过滤并显示用户列表
**And** 分页信息 SHALL 正确更新

#### Scenario: 管理员查看用户详情
**Given** 用户列表已加载
**When** 管理员点击某个用户的"详情"按钮
**Then** 系统 SHALL 显示用户详情对话框
**And** 对话框 SHALL 包含用户的基本信息、联系信息和账户信息

---

### Requirement: 分离的优惠券管理模块
系统 SHALL 提供独立的优惠券管理页面，将优惠券管理功能从 AdminDashboard 中分离出来。

#### Scenario: 管理员访问优惠券管理页面
**Given** 用户已登录且具有管理员权限（role = 1）
**When** 用户导航到 `/admin/coupons` 路由
**Then** 系统 SHALL 显示优惠券管理页面
**And** 页面 SHALL 包含优惠券模板列表、统计数据、搜索表单和创建/编辑对话框

#### Scenario: 管理员创建优惠券
**Given** 管理员在优惠券管理页面
**When** 管理员点击"新建优惠券"按钮并填写完整的优惠券信息
**Then** 系统 SHALL 验证表单数据
**And** 验证通过后 SHALL 创建优惠券模板
**And** SHALL 显示成功提示并刷新列表

#### Scenario: 管理员查看优惠券统计
**Given** 管理员在优惠券管理页面
**When** 页面加载完成
**Then** 系统 SHALL 显示优惠券统计数据
**And** 统计数据 SHALL 包括：总模板数、已领取数、已使用数、使用率

#### Scenario: 管理员查看优惠券使用记录
**Given** 优惠券列表已加载
**When** 管理员点击某个优惠券的"使用记录"按钮
**Then** 系统 SHALL 显示使用记录对话框
**And** 对话框 SHALL 包含该优惠券的使用记录列表（分页）

---

### Requirement: 分离的积分兑换管理模块
系统 SHALL 提供独立的积分兑换管理页面，将积分兑换管理功能从 AdminDashboard 中分离出来。

#### Scenario: 管理员访问积分兑换管理页面
**Given** 用户已登录且具有管理员权限（role = 1）
**When** 用户导航到 `/admin/points-exchange` 路由
**Then** 系统 SHALL 显示积分兑换管理页面
**And** 页面 SHALL 包含兑换订单列表和搜索表单

#### Scenario: 管理员处理兑换订单发货
**Given** 管理员在积分兑换管理页面
**And** 存在状态为"待发货"的兑换订单
**When** 管理员点击某个订单的"发货"按钮并填写物流信息
**Then** 系统 SHALL 更新订单状态为"已发货"
**And** SHALL 显示成功提示并刷新列表

#### Scenario: 管理员完成兑换订单
**Given** 管理员在积分兑换管理页面
**And** 存在状态为"已发货"的兑换订单
**When** 管理员点击某个订单的"完成"按钮并确认
**Then** 系统 SHALL 更新订单状态为"已完成"
**And** SHALL 显示成功提示并刷新列表

---

### Requirement: 个人中心管理员入口
系统 SHALL 在个人中心页面为管理员提供多个后台管理入口按钮。

#### Scenario: 管理员查看个人中心
**Given** 用户已登录且具有管理员权限（role = 1）
**When** 用户导航到个人中心页面（`/profile`）
**Then** 系统 SHALL 在页面底部显示"后台管理"卡片
**And** 卡片 SHALL 包含 5 个管理入口按钮：订单管理、商品管理、用户管理、优惠券管理、积分兑换管理

#### Scenario: 管理员从个人中心跳转到管理页面
**Given** 管理员在个人中心页面
**When** 管理员点击任一管理入口按钮
**Then** 系统 SHALL 导航到对应的管理页面路由
**And** 目标页面 SHALL 正常加载并显示对应的管理功能

#### Scenario: 非管理员不显示管理入口
**Given** 用户已登录但不具有管理员权限（role ≠ 1）
**When** 用户导航到个人中心页面
**Then** 系统 SHALL 不显示"后台管理"卡片

---

### Requirement: 路由配置更新
系统 SHALL 更新路由配置，添加新的管理模块路由。

#### Scenario: 访问用户管理路由
**When** 用户访问 `/admin/users` 路由
**Then** 系统 SHALL 加载 UserManagement.vue 组件（懒加载）
**And** 页面标题 SHALL 设置为"用户管理"

#### Scenario: 访问优惠券管理路由
**When** 用户访问 `/admin/coupons` 路由
**Then** 系统 SHALL 加载 CouponManagement.vue 组件（懒加载）
**And** 页面标题 SHALL 设置为"优惠券管理"

#### Scenario: 访问积分兑换管理路由
**When** 用户访问 `/admin/points-exchange` 路由
**Then** 系统 SHALL 加载 PointsExchangeManagement.vue 组件（懒加载）
**And** 页面标题 SHALL 设置为"积分兑换管理"

#### Scenario: 旧的 dashboard 路由重定向
**When** 用户访问 `/admin/dashboard` 路由
**Then** 系统 SHALL 自动重定向到 `/admin/orders` 路由

---

## MODIFIED Requirements

### Requirement: AdminDashboard 组件状态
原有的 AdminDashboard.vue 组件 SHALL 被标记为废弃，但保留作为参考。

#### Scenario: 访问废弃的 AdminDashboard
**Given** AdminDashboard.vue 组件已被标记为废弃
**When** 开发者查看该文件
**Then** 文件顶部 SHALL 包含清晰的废弃注释
**And** 注释 SHALL 指引开发者使用新的独立管理页面
