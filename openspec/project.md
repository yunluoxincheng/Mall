# Project Context

## Purpose
EasyMall 是一个全栈电商系统，提供完整的在线购物体验。系统包含用户注册登录、商品浏览与搜索、购物车管理、订单处理、会员等级体系、积分兑换、商品评论收藏等核心功能，支持管理员后台进行商品、订单、用户、评论等内容的管理。

## Tech Stack

### 后端技术栈
- **框架**: Spring Boot 4.0.1
- **语言**: Java 17
- **安全认证**: Spring Security + JWT (jjwt 0.11.5)
- **数据库**: MySQL 8.4.0
- **ORM**: MyBatis Plus 3.5.15
- **缓存**: Redis (Lettuce 连接池)
- **工具库**:
  - Lombok - 简化 Java 代码
  - Hutool 5.8.40 - Java 工具类库
  - Fastjson2 2.0.40 - JSON 处理
- **验证**: Spring Boot Validation
- **测试**: Spring Boot Test, Spring Security Test

### 前端技术栈
- **框架**: Vue 3.5.26
- **构建工具**: Vite 7.3.0
- **UI 组件库**: Element Plus 2.13.0
- **路由**: Vue Router 4.6.4
- **CSS 框架**: WindiCSS 3.5.6
- **HTTP 客户端**: Axios 1.13.2
- **Cookie 管理**: js-cookie 3.0.5, universal-cookie 7.2.2

### 基础设施
- **应用端口**: 8080
- **文件上传**: 支持图片上传（JPEG/JPG/PNG/GIF），单文件最大 5MB
- **部署环境**: 云服务器 (http://8.134.192.13)

## Project Conventions

### Code Style

#### Java 后端
- **包命名**: `org.ruikun.*`，遵循小写字母规范
- **分层架构**: Controller -> Service -> Mapper 三层架构
- **命名约定**:
  - 实体类: 使用名词单数形式，如 `User`, `Product`, `Cart`
  - DTO: 功能 + DTO，如 `UserLoginDTO`, `CartAddDTO`
  - VO: 实体 + VO，如 `UserVO`, `ProductVO`
  - Mapper: 实体 + Mapper，如 `UserMapper`, `ProductMapper`
  - Service: I + 实体 + Service，如 `IUserService`, `IProductService`
  - Controller: 实体 + Controller，如 `UserController`, `ProductController`
- **注解使用**:
  - 使用 Lombok 简化代码（@Data, @Builder, @AllArgsConstructor 等）
  - 使用 Spring Boot Validation 进行参数校验
- **异常处理**: 使用 `BusinessException` 统一业务异常
- **通用类**:
  - `PageRequest<T>`: 分页查询请求
  - `PageResult<T>`: 分页查询结果

#### 前端 Vue
- **组件命名**: PascalCase，如 `ProductList`, `UserCenter`
- **路由命名**: kebab-case，如 `/product-list`, `/user-center`
- **状态管理**: 使用 Composition API + VueUse

### Architecture Patterns

#### 分层架构
```
Controller 层: 处理 HTTP 请求，参数校验，调用 Service
     ↓
Service 层: 业务逻辑处理，事务管理
     ↓
Mapper 层: 数据库操作（MyBatis Plus）
     ↓
Database: MySQL 数据持久化
```

#### 模块划分
- **用户模块**: 用户注册、登录、信息管理
- **商品模块**: 商品浏览、搜索、分类管理
- **购物车模块**: 购物车增删改查
- **订单模块**: 订单创建、查询、状态管理
- **会员模块**: 会员等级、积分管理、签到
- **评论模块**: 商品评论、回复
- **收藏模块**: 商品收藏
- **后台管理**: 商品、订单、用户、评论、会员等级、积分商品管理

#### DTO/VO 分离
- **DTO (Data Transfer Object)**: 接收前端请求参数
- **VO (View Object)**: 返回前端展示数据
- **Entity**: 数据库实体映射

### Testing Strategy
- 使用 Spring Boot Test 进行单元测试和集成测试
- 使用 Spring Security Test 测试安全相关功能
- Service 层业务逻辑需编写单元测试
- Controller 层 API 需编写集成测试

### Git Workflow
- 分支策略: (待定)
- Commit 规范: (待定)

## Domain Context

### 核心实体
- **User**: 用户基本信息（用户名、密码、昵称、邮箱、头像、会员等级、积分余额）
- **Product**: 商品信息（名称、价格、库存、分类、描述、图片）
- **Category**: 商品分类
- **Cart**: 购物车（用户、商品、数量）
- **Order**: 订单（用户、商品、数量、金额、状态）
- **Comment**: 商品评论（用户、商品、内容、评分）
- **Favorite**: 收藏夹（用户、商品）
- **MemberLevel**: 会员等级（等级名称、所需积分、折扣）
- **PointsRecord**: 积分记录（用户、积分变动、类型）
- **UserSign**: 用户签到记录
- **PointsExchange**: 积分兑换记录

### 业务规则
- 用户注册后默认为普通会员
- 签到可获得积分奖励
- 积分可用于兑换商品
- 会员等级越高，享受的折扣越大
- 商品下架后不可购买
- 订单状态流转: 待支付 -> 已支付 -> 已发货 -> 已完成

## Important Constraints

### 技术约束
- 使用成熟稳定的技术栈，避免引入不稳定的依赖
- JWT Token 有效期为 24 小时
- 文件上传大小限制为 5MB
- 数据库使用逻辑删除（deleted 字段: 0-未删除, 1-已删除）

### 安全约束
- 用户密码必须加密存储
- JWT Secret 需要保密
- 敏感配置信息不应提交到版本控制

### 性能约束
- 使用 Redis 缓存热点数据
- 分页查询避免一次性加载大量数据

## External Dependencies

### 数据存储
- **MySQL**: 主要数据存储
- **Redis**: 缓存和会话管理

### 外部服务
- **云存储服务器**: http://8.134.192.13 - 文件上传和访问

### API 接口
- 后端 API 基础 URL: http://localhost:8080
- 前端开发服务器: (待查看配置)
