# 规格变更：经验值等级系统

## ADDED Requirements

### Requirement: 经验值作为会员升级依据

系统 **MUST** 使用**经验值**而非积分余额作为会员等级提升的唯一依据，确保用户在使用积分兑换商品后不会导致等级下降。

#### Scenario: 消费获得经验和积分

**Given** 用户当前经验为 0，积分为 0，等级为 1（普通会员）
**When** 用户完成一笔 100 元的订单
**Then** 用户经验值增加 10，积分增加 100，等级保持为 1

#### Scenario: 经验值满足升级条件

**Given** 用户当前经验为 1000，等级为 1
**And** 铜牌会员（等级 2）所需最小经验为 1000
**When** 系统检查用户等级
**Then** 用户等级自动升级为 2（铜牌会员）

#### Scenario: 积分兑换不影响等级

**Given** 用户当前经验为 1000，积分为 500，等级为 2
**When** 用户使用 500 积分兑换商品
**Then** 用户积分变为 0，经验保持 1000，等级保持 2

#### Scenario: 达到最高等级

**Given** 用户当前经验为 50000，等级为 4
**And** 钻石会员（等级 5）所需最小经验为 50000，最大经验为 NULL
**When** 系统检查用户等级
**Then** 用户等级升级为 5（钻石会员）
**And** 经验进度条显示 100%（已达到最高等级）

---

### Requirement: 会员中心展示经验进度条

会员中心页面 **SHALL** 直观展示用户的当前经验值、升级所需经验以及经验进度条。

#### Scenario: 显示经验进度

**Given** 用户已登录
**When** 用户访问会员中心页面
**Then** 页面显示当前经验值（如 "1500 经验值"）
**And** 页面显示升级所需经验（如 "升级还需 3500 经验值"）
**And** 页面显示经验进度条（如当前等级进度 10%）

#### Scenario: 中间等级进度计算

**Given** 用户当前经验为 1500
**And** 当前等级（铜牌会员）区间为 1000-4999
**When** 计算经验进度
**Then** 进度 = (1500 - 1000) / (4999 - 1000) × 100% ≈ 10%

#### Scenario: 最高等级进度显示

**Given** 用户等级为 5（钻石会员）
**And** 当前经验为 55000
**When** 显示经验进度
**Then** 进度条显示 100%
**And** 提示文本显示 "已达到最高等级"

---

### Requirement: 数据库支持经验值字段

数据库 **MUST** 添加 `experience` 字段存储用户累计经验值，并在会员等级配置表中添加经验区间字段。

#### Scenario: 用户表添加经验字段

**Given** 数据库 `user` 表存在
**When** 执行迁移脚本
**Then** `user` 表新增 `experience` 字段（INT 类型，默认值 0）
**And** 添加索引 `idx_experience` 以优化查询

#### Scenario: 会员等级表添加经验区间

**Given** 数据库 `member_level` 表存在
**When** 执行迁移脚本
**Then** `member_level` 表新增 `min_experience` 和 `max_experience` 字段
**And** 现有等级配置数据迁移至新字段（从 min_points/max_points 复制）

#### Scenario: 现有用户数据迁移

**Given** 存在用户等级为 2（铜牌会员），积分余额为 0
**When** 执行数据迁移脚本
**Then** 该用户的 experience 字段初始化为 1000（铜牌会员的最小经验）
**And** 用户等级保持为 2

---

### Requirement: 后端服务支持经验值操作

后端服务 **MUST** 提供基于经验值的等级查询、经验增加和等级升级方法。

#### Scenario: 根据经验值查询等级

**Given** 用户经验为 1500
**When** 调用 `getMemberLevelByExperience(1500)`
**Then** 返回铜牌会员（等级 2，区间 1000-4999）

#### Scenario: 增加经验并自动升级

**Given** 用户当前经验为 900，等级为 1
**When** 调用 `addExperience(userId, 100, "订单完成")`
**Then** 用户经验更新为 1000
**And** 用户等级自动升级为 2

#### Scenario: 批量获得经验

**Given** 用户当前经验为 500
**When** 完成多笔订单，累计获得 600 经验
**Then** 用户经验更新为 1100
**And** 用户等级为 2

---

### Requirement: API 接口返回经验信息

会员相关 API 接口 **SHALL** 返回用户的经验值和等级进度信息。

#### Scenario: 获取会员等级详情

**Given** 用户已登录
**When** 调用 `GET /api/member/level`
**Then** 响应包含：
  - level: 2
  - levelName: "铜牌会员"
  - currentExperience: 1500
  - minExperience: 1000
  - maxExperience: 4999
  - experienceToNextLevel: 3500

#### Scenario: 获取用户信息

**Given** 用户已登录
**When** 调用 `GET /api/user/info`
**Then** 响应包含 `experience` 字段（当前经验值）

---

## MODIFIED Requirements

### Requirement: 会员等级配置

会员等级配置 **MUST** 改用经验值而非积分定义升级区间。

#### Scenario: 等级配置基于经验

**Given** 管理员配置会员等级
**When** 设置铜牌会员
**Then** 配置字段为：
  - level: 2
  - levelName: "铜牌会员"
  - minExperience: 1000
  - maxExperience: 4999
  - discount: 0.98

#### Scenario: 兼容旧配置字段

**Given** 现有系统使用 min_points/max_points
**When** 执行迁移
**Then** min_points/max_points 字段保留（标记废弃）
**And** 新增 min_experience/max_experience 字段
**And** 数据从旧字段迁移至新字段

---

## DEPRECATED Requirements

### Requirement: 基于积分的等级判断

原有的基于积分余额判断会员等级的逻辑标记为废弃。

#### Scenario: 旧方法标记废弃

**Given** `IMemberService.getMemberLevelByPoints` 方法存在
**When** 重构服务层
**Then** 该方法标记为 `@Deprecated`
**And** 替换为 `getMemberLevelByExperience`
**And** API 响应中不再依赖 `min_points`/`max_points` 计算等级
