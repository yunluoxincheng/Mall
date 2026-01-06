# 提案：经验值升级系统重构

## 变更 ID
`refactor-member-experience-system`

## 问题陈述

### 当前问题
现有的会员升级机制基于用户的**积分余额** (`points` 字段)来判断等级，存在以下问题：

1. **积分被消耗导致等级判断错误**：用户使用积分兑换商品或优惠券后，积分余额减少，可能导致等级下降，这与会员等级"只升不降"的业务逻辑相悖

2. **升级逻辑混乱**：
   - 当前代码：`IMemberService.getMemberLevelByPoints(Integer points)` 根据积分余额查询等级
   - 数据库 `member_level` 表使用 `min_points` 和 `max_points` 字段定义等级区间
   - 用户表 `user` 的 `level` 字段可能因积分消耗而过时

3. **前端显示问题**：
   - `VipCenterPage.vue` 显示 `experience` 字段（经验值），但 `User` 实体中无此字段
   - 进度条计算逻辑依赖 `experience`，但后端未提供该数据

### 业务需求
1. **经验与积分分离**：
   - **经验值**：仅用于等级提升，不会因兑换商品而减少
   - **积分**：可用于兑换商品、优惠券等，可消耗

2. **直观的进度展示**：
   - 显示当前经验值
   - 显示升级所需经验
   - 显示经验进度条

3. **双奖励机制**：
   - 消费时同时获得积分和经验
   - 签到、评价等活动也可获得经验和积分

## 解决方案

### 核心改动
将会员升级依据从**积分余额**改为**经验值累计**，实现以下目标：

1. 数据库新增 `experience` 字段存储用户累计经验值
2. 会员等级配置表改用 `min_experience` 和 `max_experience` 定义等级区间
3. 前端展示经验进度条
4. 保持积分作为独立货币，可消耗兑换商品

### 影响范围
- **数据库**：`user` 表新增 `experience` 字段，`member_level` 表新增经验区间字段
- **后端**：`User` 实体、`MemberLevel` 实体、`IMemberService` 服务
- **前端**：会员中心页面显示经验条
- **API**：新增获取经验相关接口

## 替代方案

### 方案 A：双字段并存（推荐）
- 保留 `points` 字段用于积分兑换
- 新增 `experience` 字段用于等级判断
- **优点**：清晰分离两种货币用途
- **缺点**：需数据迁移

### 方案 B：使用累计积分字段
- 新增 `total_points_earned` 字段记录累计获得积分
- **缺点**：命名混淆（points 通常指可消耗余额）

### 方案 C：引入会员成长值表
- 创建独立的 `member_growth` 表
- **缺点**：过度设计，增加复杂度

**选择方案 A**，原因：
1. 语义清晰：`experience` 明确表示等级提升依据
2. 改动最小：仅需添加字段，无需重构表结构
3. 前端已预留：`VipCenterPage.vue` 已使用 `experience` 字段

## 依赖与风险

### 依赖项
- 无外部依赖，内部模块独立

### 风险评估
| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| 数据迁移丢失用户等级 | 高 | 迁移脚本将当前等级所需最小经验值设为初始经验 |
| 前端显示空白 | 中 | 后端提供默认值 0，前端兼容处理 |
| 升级逻辑错误 | 中 | 充分测试 `checkAndUpgradeMember` 方法 |

## 兼容性

### 向后兼容
- 保留 `points` 字段，现有积分兑换功能不受影响
- `member_level` 表保留 `min_points`/`max_points` 字段（标记废弃），新增 `min_experience`/`max_experience`

### 数据迁移
```sql
-- 1. 添加 experience 字段
ALTER TABLE `user` ADD COLUMN `experience` INT DEFAULT 0 COMMENT '经验值' AFTER `points`;

-- 2. 初始化经验值（将当前等级所需最小积分设为初始经验）
UPDATE `user` u
SET `experience` = (
  SELECT COALESCE(ml.`min_points`, 0)
  FROM `member_level` ml
  WHERE ml.`level` = u.`level`
);

-- 3. 添加经验区间字段到会员等级表
ALTER TABLE `member_level`
ADD COLUMN `min_experience` INT DEFAULT 0 COMMENT '所需最小经验' AFTER `max_points`,
ADD COLUMN `max_experience` INT COMMENT '所需最大经验' AFTER `min_experience`;

-- 4. 迁移等级配置（将积分区间复制到经验区间）
UPDATE `member_level` SET
  `min_experience` = `min_points`,
  `max_experience` = `max_points`;

-- 5. 添加索引优化查询
CREATE INDEX idx_experience ON `user`(`experience`);
```

## 验收标准

1. 用户等级基于经验值正确计算
2. 使用积分兑换商品后，用户等级保持不变
3. 会员中心页面正确显示经验进度条
4. 新用户注册默认 0 经验，等级 1
5. 消费后经验值和积分同时增加

## 相关规格
- `experience-based-leveling` - 经验值等级系统规格
