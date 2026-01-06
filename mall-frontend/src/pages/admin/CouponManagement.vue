<template>
  <div class="admin-coupon-management">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <div class="header-left">
          <el-button @click="goBack" class="back-btn" text>
            <el-icon :size="20"><ArrowLeft /></el-icon>
            <span>返回个人中心</span>
          </el-button>
        </div>
        <h1 class="page-title">优惠券管理</h1>
        <div class="header-right"></div>
      </div>
    </div>

    <!-- 搜索筛选区 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-form">
        <el-input
          v-model="couponSearch.name"
          placeholder="优惠券名称"
          class="form-item"
          clearable
        />
        <el-select
          v-model="couponSearch.type"
          placeholder="优惠券类型"
          class="form-item"
          clearable
        >
          <el-option label="固定金额" :value="1" />
          <el-option label="百分比折扣" :value="2" />
          <el-option label="新人专享" :value="3" />
          <el-option label="会员专属" :value="4" />
        </el-select>
        <el-select
          v-model="couponSearch.status"
          placeholder="状态"
          class="form-item"
          clearable
        >
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadCoupons(1)">查询</el-button>
        <el-button @click="resetCouponSearch">重置</el-button>
        <el-button type="success" @click="openCouponCreateDialog">
          <el-icon><Plus /></el-icon>
          新建优惠券
        </el-button>
      </div>
    </el-card>

    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon total">
              <el-icon :size="28"><Ticket /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ couponStatistics.totalTemplates || 0 }}</div>
              <div class="stat-label">总模板数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon claimed">
              <el-icon :size="28"><CircleCheckFilled /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ couponStatistics.totalClaimed || 0 }}</div>
              <div class="stat-label">已领取</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon used">
              <el-icon :size="28"><Select /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ couponStatistics.totalUsed || 0 }}</div>
              <div class="stat-label">已使用</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon rate">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ (couponStatistics.useRate || 0).toFixed(1) }}%</div>
              <div class="stat-label">使用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 优惠券模板列表 -->
    <el-card class="table-card" shadow="hover">
      <div class="card-header">
        <span class="card-title">优惠券模板列表</span>
        <span class="total-count">共 {{ couponTotal }} 条</span>
      </div>

      <el-table
        :data="coupons"
        stripe
        style="width: 100%"
        v-loading="couponLoading"
      >
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="优惠券名称" min-width="140" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getCouponTypeTagType(row.type)">
              {{ getCouponTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优惠信息" width="140">
          <template #default="{ row }">
            <span v-if="row.type === 1 || row.type === 3 || row.type === 4">
              ¥{{ row.discountAmount }}
            </span>
            <span v-else-if="row.type === 2">
              {{ row.discountPercentage }}折
            </span>
            <span v-if="row.minAmount > 0" class="min-amount">
              (满¥{{ row.minAmount }})
            </span>
          </template>
        </el-table-column>
        <el-table-column label="数量/领取" width="110">
          <template #default="{ row }">
            {{ row.receivedCount || 0 }} / {{ row.totalCount }}
          </template>
        </el-table-column>
        <el-table-column label="有效期" width="160">
          <template #default="{ row }">
            <div v-if="row.validDays && row.validDays > 0" class="validity-text">
              领取后 {{ row.validDays }} 天
            </div>
            <div v-else class="validity-date">
              {{ formatCouponDate(row.startTime) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="75">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="165" />
        <el-table-column label="操作" width="255" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="openCouponEditDialog(row)"
            >
              编辑
            </el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              text
              @click="toggleCouponStatus(row)"
            >
              {{ row.status === 1 ? '下架' : '上架' }}
            </el-button>
            <el-button
              type="info"
              size="small"
              text
              @click="viewCouponUsageLogs(row)"
            >
              使用记录
            </el-button>
            <el-button
              type="danger"
              size="small"
              text
              @click="handleDeleteCoupon(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="couponTotal > 0"
        v-model:current-page="couponCurrentPage"
        v-model:page-size="couponPageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="couponTotal"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="(page) => loadCoupons(page)"
        @update:page-size="() => loadCoupons(1)"
        class="pagination"
      />
    </el-card>

    <!-- 创建/编辑优惠券对话框 -->
    <el-dialog
      v-model="couponDialogVisible"
      :title="couponDialogMode === 'create' ? '创建优惠券' : '编辑优惠券'"
      width="650px"
      @close="resetCouponForm"
    >
      <el-form
        ref="couponFormRef"
        :model="couponFormData"
        :rules="couponFormRules"
        label-width="110px"
      >
        <el-form-item label="优惠券名称" prop="name">
          <el-input
            v-model="couponFormData.name"
            placeholder="请输入优惠券名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="优惠券类型" prop="type">
          <el-select
            v-model="couponFormData.type"
            placeholder="请选择优惠券类型"
            :disabled="couponDialogMode === 'edit'"
          >
            <el-option label="固定金额" :value="1" />
            <el-option label="百分比折扣" :value="2" />
            <el-option label="新人专享" :value="3" />
            <el-option label="会员专属" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item
          v-if="[1, 3, 4].includes(couponFormData.type)"
          label="优惠金额"
          prop="discountAmount"
        >
          <el-input-number
            v-model="couponFormData.discountAmount"
            :min="0"
            :precision="2"
            controls-position="right"
          />
          <span class="unit">元</span>
        </el-form-item>

        <el-form-item
          v-if="couponFormData.type === 2"
          label="折扣比例"
          prop="discountPercentage"
        >
          <el-input-number
            v-model="couponFormData.discountPercentage"
            :min="1"
            :max="100"
            :precision="2"
            controls-position="right"
          />
          <span class="unit">折（如85表示85折）</span>
        </el-form-item>

        <el-form-item
          v-if="couponFormData.type === 2"
          label="最大优惠金额"
        >
          <el-input-number
            v-model="couponFormData.maxDiscount"
            :min="0"
            :precision="2"
            controls-position="right"
          />
          <span class="unit">元（0表示无限制）</span>
        </el-form-item>

        <el-form-item label="使用门槛" prop="minAmount">
          <el-input-number
            v-model="couponFormData.minAmount"
            :min="0"
            :precision="2"
            controls-position="right"
          />
          <span class="unit">元</span>
        </el-form-item>

        <el-form-item label="发行数量" prop="totalCount">
          <el-input-number
            v-model="couponFormData.totalCount"
            :min="1"
            :step="100"
            controls-position="right"
          />
          <span class="unit">张</span>
        </el-form-item>

        <el-form-item label="会员等级限制">
          <el-select
            v-model="couponFormData.memberLevel"
            placeholder="不限制"
            clearable
          >
            <el-option label="不限制" :value="0" />
            <el-option label="青铜会员" :value="1" />
            <el-option label="白银会员" :value="2" />
            <el-option label="黄金会员" :value="3" />
            <el-option label="钻石会员" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item label="有效期类型">
          <el-radio-group v-model="couponValidityType">
            <el-radio value="fixed">固定时间段</el-radio>
            <el-radio value="relative">相对天数</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          v-if="couponValidityType === 'fixed'"
          label="有效时间段"
          prop="dateRange"
        >
          <el-date-picker
            v-model="couponFormData.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>

        <el-form-item
          v-if="couponValidityType === 'relative'"
          label="有效天数"
          prop="validDays"
        >
          <el-input-number
            v-model="couponFormData.validDays"
            :min="1"
            controls-position="right"
          />
          <span class="unit">天（领取后N天内有效）</span>
        </el-form-item>

        <el-form-item label="排序">
          <el-input-number
            v-model="couponFormData.sortOrder"
            :min="0"
            controls-position="right"
          />
        </el-form-item>

        <el-form-item label="使用说明">
          <el-input
            v-model="couponFormData.description"
            type="textarea"
            :rows="2"
            placeholder="请输入使用说明"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="couponDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="couponSubmitting" @click="submitCouponForm">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 优惠券使用记录对话框 -->
    <el-dialog
      v-model="couponUsageLogsVisible"
      title="优惠券使用记录"
      width="800px"
    >
      <el-table
        :data="couponUsageLogs"
        stripe
        style="width: 100%"
        v-loading="couponLogsLoading"
      >
        <el-table-column prop="userId" label="用户ID" width="70" />
        <el-table-column prop="couponName" label="优惠券名称" min-width="120" />
        <el-table-column prop="orderNo" label="订单号" min-width="130" />
        <el-table-column prop="orderAmount" label="订单金额" width="90">
          <template #default="{ row }">
            ¥{{ row.orderAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="90">
          <template #default="{ row }">
            ¥{{ row.discountAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="使用时间" width="160" />
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="couponLogsTotal > 0"
        v-model:current-page="couponLogsCurrentPage"
        v-model:page-size="couponLogsPageSize"
        :page-sizes="[10, 20, 50]"
        :total="couponLogsTotal"
        layout="total, sizes, prev, pager, next"
        @update:current-page="loadCouponUsageLogs"
        @update:page-size="loadCouponUsageLogs"
        class="pagination"
      />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Ticket,
  CircleCheckFilled,
  Select,
  TrendCharts,
  Plus
} from '@element-plus/icons-vue'
import {
  getCouponTemplatesAdmin,
  createCouponTemplate,
  updateCouponTemplate,
  updateCouponTemplateStatus,
  deleteCouponTemplate,
  getCouponStatistics,
  getCouponUsageLogs
} from '@/api/manager'

const router = useRouter()

// 优惠券数据
const coupons = ref([])
const couponLoading = ref(false)
const couponCurrentPage = ref(1)
const couponPageSize = ref(10)
const couponTotal = ref(0)

// 搜索条件
const couponSearch = ref({
  name: '',
  type: null,
  status: null
})

// 统计数据
const couponStatistics = ref({})

// 表单相关
const couponDialogVisible = ref(false)
const couponDialogMode = ref('create')
const couponFormRef = ref(null)
const couponFormData = ref({
  name: '',
  type: 1,
  discountAmount: 0,
  discountPercentage: 0,
  maxDiscount: 0,
  minAmount: 0,
  totalCount: 100,
  memberLevel: 0,
  validDays: 0,
  startTime: null,
  endTime: null,
  sortOrder: 0,
  description: '',
  dateRange: []
})
const couponValidityType = ref('fixed')
const couponSubmitting = ref(false)

// 使用记录
const couponUsageLogsVisible = ref(false)
const couponUsageLogs = ref([])
const couponLogsLoading = ref(false)
const couponLogsCurrentPage = ref(1)
const couponLogsPageSize = ref(10)
const couponLogsTotal = ref(0)
const currentCouponTemplateId = ref(null)

// 返回个人中心
const goBack = () => {
  router.push('/profile')
}

// 获取优惠券类型名称
const getCouponTypeName = (type) => {
  const typeMap = {
    1: '固定金额',
    2: '百分比折扣',
    3: '新人专享',
    4: '会员专属'
  }
  return typeMap[type] || '未知'
}

// 获取优惠券类型标签类型
const getCouponTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger'
  }
  return typeMap[type] || 'info'
}

// 格式化日期
const formatCouponDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 加载优惠券列表
const loadCoupons = async (page = 1) => {
  couponLoading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: couponPageSize.value,
      name: couponSearch.value.name || undefined,
      type: couponSearch.value.type,
      status: couponSearch.value.status
    }

    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await getCouponTemplatesAdmin(params)
    if (response.data && response.data.success) {
      const data = response.data.data
      coupons.value = data.records || []
      couponTotal.value = data.total || 0
      couponCurrentPage.value = page
    }
  } catch (err) {
    console.error('加载优惠券模板失败:', err)
    ElMessage.error('加载优惠券模板失败')
  } finally {
    couponLoading.value = false
  }
}

// 加载统计数据
const loadCouponStatistics = async () => {
  try {
    const response = await getCouponStatistics()
    if (response.data && response.data.success) {
      couponStatistics.value = response.data.data || {}
    }
  } catch (err) {
    console.error('加载统计数据失败:', err)
  }
}

// 重置搜索
const resetCouponSearch = () => {
  couponSearch.value = {
    name: '',
    type: null,
    status: null
  }
  loadCoupons(1)
}

// 打开创建对话框
const openCouponCreateDialog = () => {
  couponDialogMode.value = 'create'
  couponDialogVisible.value = true
  resetCouponForm()
}

// 打开编辑对话框
const openCouponEditDialog = (row) => {
  couponDialogMode.value = 'edit'
  couponDialogVisible.value = true
  couponFormData.value = { ...row }

  // 设置有效期类型
  if (row.validDays && row.validDays > 0) {
    couponValidityType.value = 'relative'
  } else {
    couponValidityType.value = 'fixed'
    if (row.startTime && row.endTime) {
      couponFormData.value.dateRange = [row.startTime, row.endTime]
    } else {
      couponFormData.value.dateRange = []
    }
  }
}

// 重置表单
const resetCouponForm = () => {
  couponFormData.value = {
    name: '',
    type: 1,
    discountAmount: 0,
    discountPercentage: 0,
    maxDiscount: 0,
    minAmount: 0,
    totalCount: 100,
    memberLevel: 0,
    validDays: 0,
    startTime: null,
    endTime: null,
    sortOrder: 0,
    description: '',
    dateRange: []
  }
  couponValidityType.value = 'fixed'
  couponFormRef.value?.clearValidate()
}

// 表单验证规则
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
        const type = couponFormData.value.type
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
        if (couponFormData.value.type === 2) {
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
  dateRange: [
    {
      validator: (rule, value, callback) => {
        if (couponValidityType.value === 'fixed' && (!value || value.length !== 2)) {
          callback(new Error('请选择有效期时间段'))
        } else {
          callback()
        }
      },
      trigger: 'change'
    }
  ],
  validDays: [
    {
      validator: (rule, value, callback) => {
        if (couponValidityType.value === 'relative' && !value) {
          callback(new Error('请输入有效天数'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 提交表单
const submitCouponForm = async () => {
  try {
    await couponFormRef.value.validate()

    // 准备提交数据
    const submitData = { ...couponFormData.value }

    // 删除不需要提交的字段
    delete submitData.dateRange

    // 处理有效期
    if (couponValidityType.value === 'fixed') {
      submitData.startTime = couponFormData.value.dateRange[0]
      submitData.endTime = couponFormData.value.dateRange[1]
      submitData.validDays = 0
    } else {
      submitData.validDays = couponFormData.value.validDays
      submitData.startTime = null
      submitData.endTime = null
    }

    couponSubmitting.value = true

    let response
    if (couponDialogMode.value === 'create') {
      response = await createCouponTemplate(submitData)
    } else {
      response = await updateCouponTemplate(submitData)
    }

    if (response.data && response.data.success) {
      ElMessage.success(couponDialogMode.value === 'create' ? '创建成功' : '更新成功')
      couponDialogVisible.value = false
      loadCoupons(couponCurrentPage.value)
      loadCouponStatistics()
    } else {
      ElMessage.error(response.data?.message || '操作失败')
    }
  } catch (err) {
    console.error('提交失败:', err)
    if (err !== 'cancel') {
      ElMessage.error('操作失败: ' + (err.response?.data?.message || err.message))
    }
  } finally {
    couponSubmitting.value = false
  }
}

// 切换状态
const toggleCouponStatus = (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '上架' : '下架'

  ElMessageBox.confirm(
    `确认${action}优惠券 "${row.name}"？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await updateCouponTemplateStatus(row.id, newStatus)
      ElMessage.success(`${action}成功`)
      loadCoupons(couponCurrentPage.value)
    } catch (err) {
      console.error('更新状态失败:', err)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

// 删除优惠券
const handleDeleteCoupon = (row) => {
  ElMessageBox.confirm(
    `确认删除优惠券 "${row.name}"？此操作不可恢复。`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await deleteCouponTemplate(row.id)
      ElMessage.success('删除成功')
      loadCoupons(couponCurrentPage.value)
      loadCouponStatistics()
    } catch (err) {
      console.error('删除失败:', err)
      ElMessage.error(err.response?.data?.message || '删除失败')
    }
  }).catch(() => {})
}

// 查看使用记录
const viewCouponUsageLogs = (row) => {
  currentCouponTemplateId.value = row.id
  couponUsageLogsVisible.value = true
  loadCouponUsageLogs()
}

// 加载使用记录
const loadCouponUsageLogs = async () => {
  couponLogsLoading.value = true
  try {
    const response = await getCouponUsageLogs({
      templateId: currentCouponTemplateId.value,
      pageNum: couponLogsCurrentPage.value,
      pageSize: couponLogsPageSize.value
    })

    if (response.data && response.data.success) {
      const data = response.data.data
      couponUsageLogs.value = data.records || []
      couponLogsTotal.value = data.total || 0
    }
  } catch (err) {
    console.error('加载使用记录失败:', err)
    ElMessage.error('加载使用记录失败')
  } finally {
    couponLogsLoading.value = false
  }
}

// 页面初始化
onMounted(() => {
  loadCoupons(1)
  loadCouponStatistics()
})
</script>

<style scoped>
.admin-coupon-management {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
  padding: 20px;
}

.admin-header {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.admin-header-content {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  width: 100%;
  padding: 0 20px;
  box-sizing: border-box;
}

.header-left {
  display: flex;
  align-items: center;
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  text-align: center;
}

.header-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 12px;
  color: #606266;
  transition: all 0.3s;
}

.back-btn:hover {
  color: #409eff;
  background-color: #ecf5ff;
}

.search-card {
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.search-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.form-item {
  flex: 1;
  min-width: 150px;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-icon.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.claimed {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.used {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.rate {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 22px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.table-card {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.total-count {
  font-size: 14px;
  color: #909399;
}

.min-amount {
  color: #909399;
  font-size: 12px;
  margin-left: 4px;
}

.validity-text,
.validity-date {
  font-size: 12px;
  color: #606266;
}

.unit {
  margin-left: 8px;
  color: #909399;
  font-size: 13px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .search-form {
    flex-direction: column;
  }

  .form-item {
    width: 100%;
  }

  .admin-header-content {
    grid-template-columns: auto 1fr;
    grid-template-rows: auto auto;
    gap: 8px;
  }

  .header-left {
    grid-column: 1;
    grid-row: 1;
  }

  .page-title {
    grid-column: 1 / -1;
    grid-row: 2;
    font-size: 20px;
    text-align: left;
  }

  .header-right {
    grid-column: 2;
    grid-row: 1;
  }

  .back-btn {
    font-size: 14px;
  }

  :deep(.el-table) {
    font-size: 12px;
  }

  .stats-row {
    flex-direction: column;
  }

  .stats-row .el-col {
    width: 100%;
    margin-bottom: 10px;
  }
}
</style>
