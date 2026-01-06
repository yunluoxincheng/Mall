# 提案: 添加用户信息编辑和收货地址管理功能

## 变更ID
`add-user-profile-and-address-management`

## 概述

本提案旨在为电子商城系统添加用户个人信息编辑功能和收货地址管理功能，提升用户体验。

### 当前问题

1. **用户信息无法修改**: 用户注册后无法修改昵称、头像、电话号码等个人信息
2. **每次下单需重复填写收货地址**: 下单时需要手动输入收货人姓名、电话和地址，无法保存和复用
3. **用户体验不佳**: 缺少个人中心页面，用户无法管理自己的账户信息

### 目标

1. 允许用户编辑个人信息（昵称、头像、电话、邮箱、性别）
2. 实现收货地址管理（添加、编辑、删除、设置默认地址）
3. 在下单页面可以选择已保存的收货地址
4. 提供个人中心页面展示用户信息和地址管理

## 涉及功能模块

本变更涉及以下功能模块：

1. **用户个人信息管理** (`user-profile`)
   - 修改用户基本信息（昵称、头像、电话、邮箱、性别）
   - 图片上传功能已存在（`/api/upload/image`），可直接复用

2. **收货地址管理** (`shipping-address`)
   - 新增收货地址
   - 编辑收货地址
   - 删除收货地址
   - 设置默认地址
   - 获取地址列表
   - 设置默认地址

3. **订单结算流程优化** (`checkout-enhancement`)
   - 修改订单结算流程，支持从地址簿选择收货地址
   - 保留手动输入收货地址的选项

## 相关规范

- **用户模块**: 现有 API 文档中已定义用户信息获取和修改接口
- **订单模块**: 现有订单创建接口支持 `receiverName`、`receiverPhone`、`receiverAddress` 字段
- **图片上传**: 现有 `/api/upload/image` 接口支持头像上传

## 实现范围

### 后端 API

1. **用户信息编辑** - 扩展现有 `PUT /api/user/info` 接口
2. **收货地址 CRUD**
   - `POST /api/address` - 添加收货地址
   - `GET /api/address/list` - 获取地址列表
   - `PUT /api/address/{id}` - 修改收货地址
   - `DELETE /api/address/{id}` - 删除收货地址
   - `PUT /api/address/{id}/default` - 设置默认地址

### 前端页面

1. **个人中心页面** (`/profile`)
   - 展示用户基本信息
   - 编辑个人信息表单
   - 头像上传组件

2. **收货地址管理** (集成在个人中心)
   - 地址列表展示
   - 添加/编辑地址对话框
   - 设置默认地址功能

3. **订单结算页面** (`/checkout`) - 修改现有页面
   - 添加地址选择组件
   - 保留手动输入选项

## 数据库变更

需要新增 `shipping_address` 表：

```sql
CREATE TABLE shipping_address (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  receiver_name VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  receiver_phone VARCHAR(20) NOT NULL COMMENT '收货人电话',
  province VARCHAR(50) COMMENT '省份',
  city VARCHAR(50) COMMENT '城市',
  district VARCHAR(50) COMMENT '区/县',
  detail_address VARCHAR(200) NOT NULL COMMENT '详细地址',
  is_default TINYINT DEFAULT 0 COMMENT '是否默认地址(0-否,1-是)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted TINYINT DEFAULT 0 COMMENT '逻辑删除(0-正常,1-删除)',
  INDEX idx_user_id (user_id)
) COMMENT='收货地址表';
```

## 非目标

以下功能不在本变更范围内：

- 多收货地址批量下单
- 地址智能推荐
- 地图定位选择地址
- 地址导入/导出

## 依赖关系

- 依赖现有图片上传功能
- 依赖现有用户认证机制
- 订单结算流程需要配合修改

## 风险与注意事项

1. **数据迁移**: 不涉及数据迁移，新增表即可
2. **向后兼容**: 订单创建接口保持向后兼容，receiver 字段继续支持
3. **性能**: 地址列表通常不会很多，不需要特别的性能优化
