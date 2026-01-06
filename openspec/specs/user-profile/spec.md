# user-profile Specification

## Purpose
TBD - created by archiving change add-user-profile-and-address-management. Update Purpose after archive.
## Requirements
### Requirement: 用户查看个人信息

系统 SHALL 允许用户查看自己的个人基本信息，包括用户名、昵称、头像、电话、邮箱、性别、积分、经验值和会员等级。

#### Scenario: 从个人中心页面查看用户信息

**Given** 用户已登录系统
**When** 用户访问个人中心页面 `/profile`
**Then** 系统应显示以下信息：
- 用户名（不可修改）
- 昵称
- 头像URL
- 手机号
- 邮箱
- 性别（0-未知，1-男，2-女）
- 当前积分
- 经验值
- 会员等级

#### Scenario: 通过API获取用户信息

**Given** 用户已登录
**When** 用户调用 `GET /api/user/info` 接口
**Then** 系统应返回完整的用户信息
**And** 返回数据应包含 `id`, `username`, `nickname`, `avatar`, `phone`, `email`, `gender`, `points`, `experience`, `level` 字段

---

### Requirement: 用户编辑个人基本信息

系统 SHALL 允许用户编辑自己的个人基本信息，包括昵称、头像、电话、邮箱和性别。

#### Scenario: 修改昵称

**Given** 用户已登录
**And** 用户在个人中心页面
**When** 用户修改昵称为新值
**And** 用户点击保存按钮
**Then** 系统应调用 `PUT /api/user/info` 接口
**And** 接口应返回成功响应
**And** 页面应显示更新后的昵称

#### Scenario: 上传头像

**Given** 用户已登录
**And** 用户在个人中心页面
**When** 用户点击头像上传组件
**And** 选择一张有效的图片文件（jpg/jpeg/png/gif，不超过5MB）
**Then** 系统应调用 `POST /api/upload/image` 接口上传图片
**And** 上传成功后调用 `PUT /api/user/info` 接口更新头像URL
**And** 页面应显示新的头像

#### Scenario: 修改手机号

**Given** 用户已登录
**And** 用户在个人中心页面
**When** 用户输入新的手机号
**And** 用户点击保存按钮
**Then** 系统应验证手机号格式（11位数字）
**And** 格式正确时调用 `PUT /api/user/info` 接口
**And** 接口应返回成功响应

#### Scenario: 修改邮箱

**Given** 用户已登录
**And** 用户在个人中心页面
**When** 用户输入新的邮箱地址
**And** 用户点击保存按钮
**Then** 系统应验证邮箱格式
**And** 格式正确时调用 `PUT /api/user/info` 接口
**And** 接口应返回成功响应

#### Scenario: 修改性别

**Given** 用户已登录
**And** 用户在个人中心页面
**When** 用户选择性别（男/女/未知）
**And** 用户点击保存按钮
**Then** 系统应调用 `PUT /api/user/info` 接口
**And** 接口应返回成功响应

---

### Requirement: 用户信息编辑表单验证

系统 SHALL 对用户提交的信息进行验证，确保数据的正确性和完整性。

#### Scenario: 验证手机号格式

**Given** 用户在编辑个人中心信息
**When** 用户输入无效的手机号格式（如非11位数字）
**And** 用户尝试保存
**Then** 系统应显示错误提示："手机号格式不正确"
**And** 不应提交数据到后端

#### Scenario: 验证邮箱格式

**Given** 用户在编辑个人中心信息
**When** 用户输入无效的邮箱格式（如不含@符号）
**And** 用户尝试保存
**Then** 系统应显示错误提示："邮箱格式不正确"
**And** 不应提交数据到后端

#### Scenario: 验证昵称长度

**Given** 用户在编辑个人中心信息
**When** 用户输入超过20个字符的昵称
**And** 用户尝试保存
**Then** 系统应显示错误提示："昵称长度不能超过20个字符"
**And** 不应提交数据到后端

---

### Requirement: 头像上传验证

系统 SHALL 对上传的头像文件进行验证，确保文件类型和大小符合要求。

#### Scenario: 上传不支持的文件类型

**Given** 用户在个人中心页面
**When** 用户尝试上传非图片文件（如.pdf, .doc）
**Then** 系统应显示错误提示："仅支持 jpg、jpeg、png、gif 格式的图片"
**And** 不应上传文件

#### Scenario: 上传超大文件

**Given** 用户在个人中心页面
**When** 用户尝试上传超过5MB的图片
**Then** 系统应显示错误提示："图片大小不能超过5MB"
**And** 不应上传文件

#### Scenario: 上传成功后更新用户头像

**Given** 用户已选择有效的图片文件
**When** 文件上传成功
**Then** 系统应获取上传后的图片URL
**And** 自动调用用户信息更新接口保存头像URL
**And** 页面应显示新的头像图片

