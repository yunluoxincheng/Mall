# 设计文档：完善优惠券系统

## 架构概述

本增强在现有优惠券系统基础上进行功能补全，不涉及架构性变更。

## 现有系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                         前端层 (Vue 3)                       │
├─────────────────────────────────────────────────────────────┤
│  个人中心      │    优惠券中心     │   后台管理面板          │
│  Profile.vue  │ CouponCenter.vue │ AdminDashboard.vue      │
└───────────────┴──────────────────┴─────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                       API 层 (Axios)                         │
├─────────────────────────────────────────────────────────────┤
│  /api/coupon/*       │  /api/admin/coupon/*                 │
│  (用户端优惠券API)    │  (管理端优惠券API)                   │
└──────────────────────┴──────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    服务层 (Spring Boot)                      │
├─────────────────────────────────────────────────────────────┤
│  CouponServiceImpl    │  CouponAdminServiceImpl            │
│  (用户优惠券服务)      │  (优惠券管理服务)                   │
└──────────────────────┴──────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    数据层 (MyBatis Plus)                     │
├─────────────────────────────────────────────────────────────┤
│  CouponTemplate      │  UserCoupon      │  CouponUsageLog   │
│  (优惠券模板表)       │  (用户优惠券表)  │  (使用记录表)      │
└──────────────────────┴─────────────────┴───────────────────┘
```

## 组件设计

### 1. 个人中心优惠券入口

**组件**: `Profile.vue`

**变更**:
```javascript
// 当前实现 (Profile.vue:532-536)
const goToCoupons = () => {
  ElMessage.info('跳转到优惠券页面')
  // router.push('/user/coupons')
}

// 修改为
const goToCoupons = () => {
  router.push('/coupon-center')
}
```

**数据流**:
```
用户点击优惠券资产项
    │
    ▼
goToCoupons() 函数触发
    │
    ▼
Vue Router 跳转到 /coupon-center
    │
    ▼
CouponCenter.vue 组件加载
    │
    ▼
调用 getCouponTemplates 和 getMyCoupons API
```

### 2. 后台优惠券管理页面

**新建组件**: `CouponManagement.vue`

**页面结构**:
```
┌─────────────────────────────────────────────────────────────┐
│  优惠券管理                                        [返回]     │
├─────────────────────────────────────────────────────────────┤
│  搜索筛选区                                                  │
│  [名称输入] [类型选择] [状态选择] [查询] [重置]              │
│                                        [+ 新建优惠券]        │
├─────────────────────────────────────────────────────────────┤
│  统计卡片区域                                                │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐       │
│  │总模板数  │ │  已领取  │ │  已使用  │ │  使用率  │       │
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘       │
├─────────────────────────────────────────────────────────────┤
│  优惠券模板列表                                              │
│  ┌──────┬─────────┬──────┬──────┬──────┬──────┬──────────┐ │
│  │ ID   │ 名称    │ 类型  │ 数量 │ 状态 │ 操作 │          │ │
│  ├──────┼─────────┼──────┼──────┼──────┼──────┼──────────┤ │
│  │ 1    │ 新人券  │ 满减  │ 1000 │ 上架 │ 编辑 │ 详情/删除 │ │
│  └──────┴─────────┴──────┴──────┴──────┴──────┴──────────┘ │
├─────────────────────────────────────────────────────────────┤
│  分页控件                                                    │
│  共 XX 条 [每页显示] ◀ 1 2 3 ▶                              │
└─────────────────────────────────────────────────────────────┘
```

**状态管理**:
```javascript
const couponManagementState = {
  // 搜索筛选
  searchForm: {
    name: '',
    type: null,
    status: null
  },

  // 列表数据
  templates: [],
  loading: false,
  currentPage: 1,
  pageSize: 10,
  total: 0,

  // 统计数据
  statistics: {
    totalTemplates: 0,
    totalClaimed: 0,
    totalUsed: 0,
    claimRate: 0,
    useRate: 0
  },

  // 对话框状态
  dialogVisible: false,
  dialogMode: 'create', // 'create' | 'edit'
  currentTemplate: null,

  // 使用记录对话框
  usageLogsVisible: false,
  usageLogs: []
}
```

### 3. 优惠券表单设计

**创建/编辑优惠券表单字段**:

| 字段 | 类型 | 必填 | 说明 | 验证规则 |
|------|------|------|------|----------|
| name | String | 是 | 优惠券名称 | 1-100字符 |
| type | Integer | 是 | 优惠券类型 | 1=固定金额 2=百分比 3=新人专享 4=会员专属 |
| discountAmount | Decimal | 条件 | 优惠金额 | type=1,3,4时必填，>=0 |
| discountPercentage | Decimal | 条件 | 折扣比例 | type=2时必填，1-100 |
| minAmount | Decimal | 是 | 使用门槛 | >=0 |
| maxDiscount | Decimal | 否 | 最大优惠金额 | type=2时使用 |
| totalCount | Integer | 是 | 发行总数量 | >0 |
| validDays | Integer | 条件 | 有效天数 | 与startTime/endTime二选一，>0 |
| startTime | DateTime | 条件 | 有效期开始 | 与validDays二选一 |
| endTime | DateTime | 条件 | 有效期结束 | 与validDays二选一 |
| memberLevel | Integer | 否 | 会员等级限制 | 0=不限制，1-5对应等级 |
| description | String | 否 | 使用说明 | <=500字符 |
| sortOrder | Integer | 否 | 排序 | |

## API接口设计

### 新增前端API函数

**文件**: `mall-frontend/src/api/manager.js`

```javascript
// ==================== 管理端优惠券API ====================

/**
 * 获取优惠券模板列表（管理端）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @param {string} params.name - 优惠券名称（可选）
 * @param {string} params.type - 优惠券类型（可选）
 * @param {number} params.status - 状态（可选）
 * @returns {Promise}
 */
export function getCouponTemplatesAdmin(params) {
  return axios.get('/admin/coupon/templates', { params })
}

/**
 * 获取优惠券模板详情
 * @param {number} id - 模板ID
 * @returns {Promise}
 */
export function getCouponTemplateDetail(id) {
  return axios.get(`/admin/coupon/template/${id}`)
}

/**
 * 创建优惠券模板
 * @param {Object} data - 优惠券模板数据
 * @returns {Promise}
 */
export function createCouponTemplate(data) {
  return axios.post('/admin/coupon/template', data)
}

/**
 * 更新优惠券模板
 * @param {Object} data - 优惠券模板数据
 * @returns {Promise}
 */
export function updateCouponTemplate(data) {
  return axios.put('/admin/coupon/template', data)
}

/**
 * 更新优惠券模板上下架状态
 * @param {number} id - 模板ID
 * @param {number} status - 状态：0=下架，1=上架
 * @returns {Promise}
 */
export function updateCouponTemplateStatus(id, status) {
  return axios.put(`/admin/coupon/template/${id}/status`, null, {
    params: { status }
  })
}

/**
 * 删除优惠券模板
 * @param {number} id - 模板ID
 * @returns {Promise}
 */
export function deleteCouponTemplate(id) {
  return axios.delete(`/admin/coupon/template/${id}`)
}

/**
 * 获取优惠券统计数据
 * @param {number} templateId - 模板ID（可选，不传则返回全局统计）
 * @returns {Promise}
 */
export function getCouponStatistics(templateId) {
  return axios.get('/admin/coupon/statistics', {
    params: templateId ? { templateId } : undefined
  })
}

/**
 * 获取优惠券使用记录
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getCouponUsageLogs(params) {
  return axios.get('/admin/coupon/usage-logs', { params })
}
```

## 数据验证

### 前端验证规则

```javascript
const couponFormRules = {
  name: [
    { required: true, message: '请输入优惠券名称', trigger: 'blur' },
    { min: 1, max: 100, message: '长度在 1 到 100 个字符', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择优惠券类型', trigger: 'change' }
  ],
  discountAmount: [
    {
      validator: (rule, value, callback) => {
        const type = form.type
        if ([1, 3, 4].includes(type)) {
          if (!value || value <= 0) {
            callback(new Error('请输入有效的优惠金额'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  discountPercentage: [
    {
      validator: (rule, value, callback) => {
        if (form.type === 2) {
          if (!value || value <= 0 || value > 100) {
            callback(new Error('折扣比例必须在 1-100 之间'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  minAmount: [
    { required: true, message: '请输入使用门槛', trigger: 'blur' },
    { type: 'number', min: 0, message: '门槛不能小于 0', trigger: 'blur' }
  ],
  totalCount: [
    { required: true, message: '请输入发行数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '数量必须大于 0', trigger: 'blur' }
  ],
  // 有效期验证：validDays 和 (startTime + endTime) 二选一
  validDays: [
    {
      validator: (rule, value, callback) => {
        if (!form.startTime && !form.endTime && !value) {
          callback(new Error('请设置有效期'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}
```

## 错误处理

### 前端错误处理策略

```javascript
// API 调用错误处理
try {
  const response = await createCouponTemplate(formData)
  if (response.data?.success) {
    ElMessage.success('创建成功')
    // 刷新列表
    loadTemplates()
    dialogVisible.value = false
  } else {
    ElMessage.error(response.data?.message || '创建失败')
  }
} catch (error) {
  console.error('创建优惠券模板失败:', error)
  if (error.response?.data?.message) {
    ElMessage.error(error.response.data.message)
  } else {
    ElMessage.error('创建失败，请稍后重试')
  }
}
```

### 常见错误码处理

| 错误码 | 处理方式 |
|--------|----------|
| COUPON_TEMPLATE_NOT_FOUND | 提示优惠券模板不存在 |
| COUPON_ALREADY_RECEIVED | 提示已领取过该优惠券 |
| COUPON_OUT_OF_STOCK | 提示优惠券已领完 |
| COUPON_EXPIRED | 提示优惠券已过期 |
| UNAUTHORIZED | 跳转到登录页面 |

## 性能考虑

1. **列表分页**: 所有列表查询都使用分页，避免一次性加载大量数据
2. **防抖处理**: 搜索输入使用防抖，避免频繁API调用
3. **缓存策略**: 统计数据可以短期缓存（1-2分钟）
4. **懒加载**: 使用记录对话框按需加载

## 安全考虑

1. **权限验证**: 所有管理端API需要ADMIN角色
2. **输入验证**: 前后端双重验证，防止恶意输入
3. **操作确认**: 删除操作需要二次确认
4. **审计日志**: 记录所有管理操作

## 兼容性

- Vue 3.5+
- Element Plus 2.13+
- 现代浏览器（Chrome, Firefox, Safari, Edge 最新版本）
