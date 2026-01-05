# Capability Spec: Daily Sign In

## Overview

用户每日签到可获得积分奖励，连续签到有额外奖励。

## ADDED Requirements

### Requirement: Daily Sign In

Users MUST be able to perform daily sign-in to earn points rewards.

#### Scenario: 用户签到

**Given** 用户已登录
**And** 用户今日未签到
**When** 用户在个人中心点击"签到"按钮
**Then** 应调用 `POST /api/signin/do` API

**And** 成功后：
- 显示"签到成功！获得X积分"提示
- 更新用户积分显示
- 按钮变为"已签到"状态
- 更新连续签到天数

**And** 如果今日已签到：
- 显示"今日已签到"提示
- 按钮显示为禁用状态

### Requirement: Display Sign In Status

The profile page SHALL display the user's sign-in status and continuous days count.

#### Scenario: 加载个人中心时显示签到状态

**Given** 用户已登录
**When** 用户访问个人中心 (`/profile`)
**Then** 应调用 `GET /api/signin/status` API

**And** 页面应显示：
- 今日是否已签到
- 连续签到天数
- 签到按钮（未签到时可点击）

### Requirement: Display Continuous Days

The system SHALL display the user's continuous sign-in days count.

#### Scenario: 显示连续签到天数

**Given** 用户已登录
**When** 用户访问个人中心
**Then** 应调用 `GET /api/signin/continuous` API

**And** 页面应显示：
- 连续签到 X 天
- 鼓励语（如："已连续签到X天，继续加油！"）

## API Specifications

### Sign In
```
POST /api/signin/do

Response:
{
  "success": true,
  "data": {
    "pointsEarned": 10,        // 本次获得的积分
    "continuousDays": 5,       // 连续签到天数
    "totalPoints": 1000        // 总积分
  }
}
```

### Get Sign In Status
```
GET /api/signin/status

Response:
{
  "success": true,
  "data": true  // true: 今日已签到, false: 今日未签到
}
```

### Get Continuous Days
```
GET /api/signin/continuous

Response:
{
  "success": true,
  "data": 5  // 连续签到天数
}
```

## UI Changes

### Profile.vue
- 添加签到组件，包括：
  - 签到按钮
  - 签到状态显示（已签到/未签到）
  - 连续签到天数显示
  - 积分奖励提示

### Component Design
```
┌─────────────────────────────────┐
│  每日签到                        │
├─────────────────────────────────┤
│  🔥 已连续签到 5 天              │
│                                 │
│  [✓ 已签到] 或 [立即签到]       │
│                                 │
│  今日签到 +10 积分               │
└─────────────────────────────────┘
```

## Points Rules

- 每日签到基础奖励：10 积分
- 连续签到额外奖励（可选，由后端实现）：
  - 连续 7 天：额外 +5 积分
  - 连续 30 天：额外 +20 积分
