# 实现任务清单

## 任务顺序

本变更涉及后端API开发、数据库迁移和前端页面开发。任务按依赖顺序排列。

---

## 阶段一：数据库层

### 1. 创建数据库迁移脚本

**描述**: 创建 Flyway 迁移脚本添加 `shipping_address` 表

**文件**: `mall-backend/src/main/resources/db/migration/V{version}__Add_shipping_address_table.sql`

**内容**:
- 创建 `shipping_address` 表，包含字段：
  - `id` (BIGINT, PRIMARY KEY, AUTO_INCREMENT)
  - `user_id` (BIGINT, NOT NULL, 用户ID)
  - `receiver_name` (VARCHAR(50), NOT NULL, 收货人姓名)
  - `receiver_phone` (VARCHAR(20), NOT NULL, 收货人电话)
  - `province` (VARCHAR(50), 省份)
  - `city` (VARCHAR(50), 城市)
  - `district` (VARCHAR(50), 区/县)
  - `detail_address` (VARCHAR(200), NOT NULL, 详细地址)
  - `is_default` (TINYINT, DEFAULT 0, 是否默认地址)
  - `create_time` (DATETIME)
  - `update_time` (DATETIME)
  - `deleted` (TINYINT, DEFAULT 0, 逻辑删除)
- 添加索引 `idx_user_id` on `user_id`

**验证**: 启动应用后检查表是否正确创建

---

## 阶段二：后端开发

### 2. 创建收货地址实体类

**描述**: 创建 `ShippingAddress` 实体类

**文件**: `mall-backend/src/main/java/org/ruikun/entity/ShippingAddress.java`

**内容**:
- 使用 MyBatis Plus 注解
- 包含表字段映射
- 使用 Lombok `@Data` 注解

**依赖**: 任务1

---

### 3. 创建收货地址 Mapper

**描述**: 创建地址数据访问层接口

**文件**: `mall-backend/src/main/java/org/ruikun/mapper/ShippingAddressMapper.java`

**内容**:
- 继承 `BaseMapper<ShippingAddress>`
- 无需额外方法（使用 MyBatis Plus）

**依赖**: 任务2

---

### 4. 创建收货地址 DTO

**描述**: 创建请求和响应数据传输对象

**文件**:
- `mall-backend/src/main/java/org/ruikun/dto/AddressAddDTO.java` (添加地址)
- `mall-backend/src/main/java/org/ruikun/dto/AddressUpdateDTO.java` (更新地址)
- `mall-backend/src/main/java/org/ruikun/vo/AddressVO.java` (地址视图)

**内容**:
- 字段验证注解
- 包含完整地址信息字段

**依赖**: 任务2

---

### 5. 创建收货地址 Service 接口和实现

**描述**: 实现地址管理业务逻辑

**文件**:
- `mall-backend/src/main/java/org/ruikun/service/IAddressService.java`
- `mall-backend/src/main/java/org/ruikun/service/impl/AddressServiceImpl.java`

**方法**:
- `addAddress(userId, AddressAddDTO)` - 添加地址（第一个地址自动设为默认）
- `updateAddress(addressId, userId, AddressUpdateDTO)` - 更新地址
- `deleteAddress(addressId, userId)` - 删除地址（删除默认地址时自动设置新默认）
- `setAddressDefault(addressId, userId)` - 设置默认地址
- `getAddressList(userId)` - 获取用户地址列表

**依赖**: 任务3, 任务4

---

### 6. 创建收货地址 Controller

**描述**: 暴露地址管理 REST API

**文件**: `mall-backend/src/main/java/org/ruikun/controller/AddressController.java`

**接口**:
- `POST /api/address` - 添加收货地址
- `GET /api/address/list` - 获取地址列表
- `PUT /api/address/{id}` - 修改收货地址
- `DELETE /api/address/{id}` - 删除收货地址
- `PUT /api/address/{id}/default` - 设置默认地址

**依赖**: 任务5

---

### 7. 更新 API 文档

**描述**: 在 API.md 中添加收货地址模块文档

**文件**: `mall-backend/docs/API.md`

**内容**:
- 添加收货地址管理模块章节
- 包含所有接口的详细说明（请求参数、响应示例、错误码）

**依赖**: 任务6

---

## 阶段三：前端开发

### 8. 创建个人中心页面

**描述**: 创建用户个人中心页面

**文件**: `mall-frontend/src/pages/Profile.vue`

**内容**:
- 展示用户基本信息（头像、昵称、手机、邮箱、性别、积分、等级）
- 编辑个人信息表单
- 头像上传组件（复用现有上传功能）
- Tab 切换（基本信息、收货地址管理）

**依赖**: 任务7

---

### 9. 创建收货地址管理组件

**描述**: 创建地址管理独立组件

**文件**: `mall-frontend/src/components/AddressManager.vue`

**内容**:
- 地址列表展示（卡片形式）
- 添加/编辑地址对话框
- 设置默认地址按钮
- 删除地址确认
- 地址表单验证

**依赖**: 任务7

---

### 10. 创建地址选择组件

**描述**: 创建用于订单结算的地址选择组件

**文件**: `mall-frontend/src/components/AddressSelector.vue`

**内容**:
- 显示用户地址列表
- 单选地址
- 默认地址预选
- "手动输入"切换选项

**依赖**: 任务7, 任务9

---

### 11. 修改订单结算页面

**描述**: 更新 Checkout.vue 集成地址选择功能

**文件**: `mall-frontend/src/pages/Checkout.vue`

**变更**:
- 在收货地址区域集成 `AddressSelector` 组件
- 保留手动输入表单（作为备选）
- 选中地址后自动填充表单字段

**依赖**: 任务10

---

### 12. 添加前端 API 方法

**描述**: 在 api/manager.js 中添加地址管理相关方法

**文件**: `mall-frontend/src/api/manager.js`

**方法**:
- `addAddress(data)` - 添加地址
- `getAddressList()` - 获取地址列表
- `updateAddress(id, data)` - 更新地址
- `deleteAddress(id)` - 删除地址
- `setDefaultAddress(id)` - 设置默认地址

**依赖**: 任务7

---

### 13. 添加个人中心路由

**描述**: 在路由配置中添加个人中心页面路由

**文件**: `mall-frontend/src/router/index.js`

**内容**:
- 添加 `/profile` 路由指向 `Profile.vue`
- 设置路由元信息（标题、需要认证）

**依赖**: 任务8

---

## 阶段四：测试与集成

### 14. 后端单元测试

**描述**: 编写 AddressService 的单元测试

**文件**: `mall-backend/src/test/java/org/ruikun/service/AddressServiceTest.java`

**测试场景**:
- 添加第一个地址自动设为默认
- 添加多个地址
- 设置新默认地址
- 删除默认地址自动设置新默认
- 地址数量限制

**依赖**: 任务5

---

### 15. 前后端集成测试

**描述**: 手动测试完整功能流程

**测试场景**:
1. 访问个人中心查看用户信息
2. 修改昵称、头像、手机号
3. 添加多个收货地址
4. 设置默认地址
5. 编辑和删除地址
6. 在订单结算页选择地址
7. 提交订单验证地址信息

**依赖**: 任务13

---

### 16. 更新项目文档

**描述**: 更新 README.md 或 CHANGELOG.md

**文件**: 项目根目录文档

**内容**:
- 记录新功能添加
- 更新功能清单

**依赖**: 任务15

---

## 可并行任务

以下任务可以并行开发：

- **并行组1**: 任务8、9、10（前端组件开发）
- **并行组2**: 任务14（后端测试）可与任务11+同步进行

## 关键依赖路径

```
任务1 (数据库) → 任务2 → 任务3 → 任务4 → 任务5 → 任务6 → 任务7
                                                               ↓
任务12 ← ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─
                                                               ↓
                         任务8 ← → 任务9 ← → 任务10 ← → 任务11
                                                               ↓
                         任务13 ← → 任务14 ← → 任务15 ← → 任务16
```

## 完成标准

- [ ] 所有后端接口正常工作
- [ ] 前端页面无console错误
- [ ] 地址CRUD功能完整可用
- [ ] 订单结算可正确选择地址
- [ ] 表单验证正确生效
- [ ] API文档已更新
- [ ] 单元测试通过
