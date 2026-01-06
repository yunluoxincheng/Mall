# 任务清单：经验值升级系统重构

## 数据库层 (DB)

- [x] DB-01: 创建数据库迁移脚本 `V7__Add_experience_fields.sql`
  - 添加 `user.experience` 字段
  - 添加 `member_level.min_experience` / `max_experience` 字段
  - 添加索引 `idx_experience`
  - 编写数据迁移逻辑（将当前等级的 min_points 迁移为 experience）

- [ ] DB-02: 执行迁移并验证
  - 在测试环境执行迁移
  - 验证现有用户等级未丢失
  - 验证新用户注册默认 experience=0

## 后端实体层 (Entity)

- [x] BE-01: 更新 `User` 实体
  - 添加 `experience` 字段及 Javadoc 注释
  - 确保字段映射到数据库列

- [x] BE-02: 更新 `MemberLevel` 实体
  - 添加 `minExperience` 字段
  - 添加 `maxExperience` 字段
  - 标记 `minPoints`/`maxPoints` 为 `@Deprecated`（保留兼容）

## 后端服务层 (Service)

- [x] BS-01: 重构 `MemberServiceImpl.getMemberLevelByPoints`
  - 重命名为 `getMemberLevelByExperience`
  - 改用 `min_experience`/`max_experience` 查询

- [x] BS-02: 更新 `MemberServiceImpl.checkAndUpgradeMember`
  - 改用 experience 字段判断升级条件
  - 保持积分和经验分开记录

- [x] BS-03: 新增 `addExperience` 方法
  - 增加用户经验值
  - 自动检查并升级等级
  - 记录经验变动日志（可选）

- [x] BS-04: 更新订单服务
  - 订单完成后同时增加积分和经验
  - 配置经验/积分获得比例

## 后端控制器层 (Controller)

- [x] BC-01: 更新 `MemberController`
  - 确保 `/member/level` 接口返回 experience 相关信息
  - 新增字段：`currentExperience`, `minExperience`, `maxExperience`, `experienceToNextLevel`

- [x] BC-02: 更新用户信息接口
  - `/user/info` 返回 experience 字段（通过 UserVO）

## API 文档

- [x] AD-01: 更新 `mall-backend/docs/API.md`
  - 会员模块接口增加 experience 字段说明
  - 更新请求/响应示例

## 前端页面 (Vue)

- [x] FE-01: 更新 `VipCenterPage.vue`
  - 确认 API 返回 experience 字段
  - 验证进度条计算逻辑

- [x] FE-02: 更新 API 客户端 (`api/manager.js`)
  - 确认类型定义包含 experience（如有 TypeScript）

## 测试

- [ ] T-01: 编写会员升级逻辑单元测试
  - 测试经验值增加后等级正确升级
  - 测试积分消耗不影响等级

- [ ] T-02: 编写集成测试
  - 测试订单完成后的经验/积分增加
  - 测试积分兑换后等级保持不变

- [ ] T-03: 手动测试
  - 新用户注册流程
  - 会员中心经验条显示
  - 订单完成后等级升级

## 部署

- [ ] D-01: 准备生产环境迁移脚本
- [ ] D-02: 在生产环境执行数据库迁移
- [ ] D-03: 部署后端代码
- [ ] D-04: 部署前端代码
- [ ] D-05: 验证生产环境功能正常

---

## 任务依赖关系

```
DB-01 → DB-02
  ↓
BE-01, BE-02 → BS-01, BS-02, BS-03 → BC-01, BC-02 → AD-01
                                            ↓
                                        FE-01, FE-02 → T-01, T-02 → T-03 → D-01 ~ D-05
```

## 实施总结

已完成的核心实现：
1. 数据库迁移脚本已创建（包含字段添加和数据迁移）
2. 后端实体层已更新（User、MemberLevel、UserVO）
3. 服务层已重构（新增 getMemberLevelByExperience、addExperience 方法）
4. 订单服务已更新（确认收货时同时增加积分和经验）
5. API 文档已更新（会员模块和用户模块）
6. 前端页面已验证（VipCenterPage.vue 已正确实现经验值显示）

剩余任务：
- 数据库迁移执行（DB-02）
- 单元测试和集成测试（T-01, T-02）
- 手动测试和生产环境部署（T-03, D-01 ~ D-05）
