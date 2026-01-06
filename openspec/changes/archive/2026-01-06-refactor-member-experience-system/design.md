# 设计文档：经验值升级系统重构

## 架构概述

### 系统边界
本变更仅影响会员等级系统，不涉及积分兑换、优惠券等其他模块。

### 核心概念

| 概念 | 定义 | 用途 |
|------|------|------|
| **经验值 (Experience)** | 用户累计获得的成长值，不会减少 | 决定会员等级 |
| **积分 (Points)** | 可消费的虚拟货币 | 兑换商品、优惠券 |
| **会员等级** | 根据经验值划分的用户层级 | 决定折扣率、权益 |

## 数据模型

### ER 图变更

#### 修改前
```
user (id, username, ..., points, level, ...)
member_level (level, level_name, min_points, max_points, ...)
```

#### 修改后
```
user (id, username, ..., points, experience, level, ...)
                                               ↑ 新增
member_level (level, level_name, min_points, max_points, min_experience, max_experience, ...)
                                                              ↑ 新增            ↑ 新增
```

### 字段说明

#### user.experience
| 属性 | 值 |
|------|------|
| 类型 | INT |
| 默认值 | 0 |
| 非空 | 是 |
| 索引 | idx_experience |
| 说明 | 用户累计经验值，用于等级提升 |

#### member_level.min_experience / max_experience
| 属性 | 值 |
|------|------|
| 类型 | INT |
| 默认值 | 0 (min), NULL (max, 最高等级) |
| 说明 | 定义该等级所需经验区间 |

### 示例数据

| level | level_name | min_experience | max_experience |
|-------|-----------|----------------|----------------|
| 1 | 普通会员 | 0 | 999 |
| 2 | 铜牌会员 | 1000 | 4999 |
| 3 | 银牌会员 | 5000 | 19999 |
| 4 | 金牌会员 | 20000 | 49999 |
| 5 | 钻石会员 | 50000 | NULL |

## 服务层设计

### 核心服务方法

#### IMemberService 接口变更

```java
/**
 * 根据用户经验值获取对应的会员等级
 * @param experience 用户经验值
 * @return 会员等级实体
 */
MemberLevel getMemberLevelByExperience(Integer experience);

/**
 * 增加用户经验值并检查升级
 * @param userId 用户ID
 * @param experience 增加的经验值
 * @param source 经验来源（订单、签到、评价等）
 */
void addExperience(Long userId, Integer experience, String source);

/**
 * 获取用户会员等级信息（包含经验进度）
 * @param userId 用户ID
 * @return 会员等级VO，包含当前经验、等级区间等
 */
MemberLevelVO getMemberLevelDetail(Long userId);
```

#### MemberLevelVO 新增字段

```java
private Integer currentExperience;      // 当前经验值
private Integer minExperience;          // 当前等级最小经验
private Integer maxExperience;          // 当前等级最大经验（null 表示最高级）
private Integer experienceToNextLevel;  // 升级所需经验
```

### 经验获得规则

| 行为 | 经验奖励 | 积分奖励 | 备注 |
|------|----------|----------|------|
| 完成订单 | 订单金额的 10% | 订单金额的 100% | 100元订单 = 10经验 + 100积分 |
| 每日签到 | 5 | 10 | |
| 商品评价 | 20 | 50 | |
| 新用户注册 | 0 | 0 | 等级 1，经验 0 |

### 升级判断逻辑

```
当前经验值 >= 下一等级最小经验 → 升级
```

```java
// 伪代码
void checkAndUpgradeMember(Long userId) {
    User user = getUserById(userId);
    MemberLevel currentLevel = getLevelById(user.getLevel());
    MemberLevel nextLevel = getLevelById(user.getLevel() + 1);

    if (nextLevel != null && user.getExperience() >= nextLevel.getMinExperience()) {
        user.setLevel(nextLevel.getLevel());
        updateUser(user);
        // 发放升级奖励（优惠券、积分等）
        grantUpgradeReward(userId, nextLevel);
    }
}
```

## API 设计

### GET /member/level（扩展）

**响应新增字段**：
```json
{
  "success": true,
  "data": {
    "level": 2,
    "levelName": "铜牌会员",
    "discount": 0.98,
    "currentExperience": 1500,
    "minExperience": 1000,
    "maxExperience": 4999,
    "experienceToNextLevel": 3500
  }
}
```

### GET /user/info（扩展）

**响应新增字段**：
```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "testuser",
    "points": 500,
    "experience": 1500,  // 新增
    "level": 2
  }
}
```

## 前端交互

### 经验条计算

```
progress = (currentExperience - minExperience) / (maxExperience - minExperience) × 100%
```

### 显示逻辑

| 场景 | 显示文本 |
|------|----------|
| 未达到下一级 | "升级还需 X 经验值" |
| 满足升级条件 | "已达到升级条件" |
| 已是最高级 | "已达到最高等级" |

## 兼容性处理

### 向后兼容策略

1. **保留 min_points/max_points 字段**
   - 添加 `@Deprecated` 注解
   - API 响应中继续返回（标记废弃）

2. **数据迁移**
   - 现有用户的 experience 初始化为当前等级的 min_experience
   - 避免用户等级突然下降

3. **前端降级**
   - 如果 API 未返回 experience，默认显示 0
   - 进度条显示 "加载中..."

## 性能优化

### 数据库索引
```sql
CREATE INDEX idx_experience ON `user`(`experience`);
```

### 查询优化
```java
// 批量查询用户等级时，使用索引
@Select("SELECT * FROM member_level WHERE #{experience} >= min_experience " +
        "AND (max_experience IS NULL OR #{experience} <= max_experience)")
MemberLevel getLevelByExperience(@Param("experience") Integer experience);
```

## 安全考虑

1. **经验值不可减少**：前端不提供减少经验的接口
2. **防止作弊**：后端验证经验来源合法性
3. **并发控制**：使用事务确保经验增加和等级升级原子性

## 测试场景

| 场景 | 输入 | 预期输出 |
|------|------|----------|
| 新用户注册 | experience=0 | level=1 |
| 首次消费 | 100元订单 | experience+10, level不变 |
| 累计消费 | 多笔订单总计1000元 | experience=1000, level升级到2 |
| 积分兑换 | 消耗500积分 | experience不变, level不变 |
| 最高等级 | experience=50000+ | level=5, 进度条100% |
