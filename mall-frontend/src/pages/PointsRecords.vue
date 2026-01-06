<template>
  <div class="points-records-page">
    <!-- 返回按钮 -->
    <div class="back-header">
      <el-button type="primary" plain @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">积分记录</h1>
      <p class="page-subtitle">查看您的积分变动历史</p>
    </div>

    <div class="points-container">
      <!-- 积分统计卡片 -->
      <el-card class="points-summary" shadow="hover">
        <div class="summary-grid">
          <div class="summary-item">
            <div class="summary-icon">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-label">当前积分</div>
              <div class="summary-value">{{ currentPoints }}</div>
            </div>
          </div>
          <div class="summary-item">
            <div class="summary-icon received">
              <el-icon><Plus /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-label">本月获得</div>
              <div class="summary-value">{{ monthEarned }}</div>
            </div>
          </div>
          <div class="summary-item">
            <div class="summary-icon spent">
              <el-icon><Minus /></el-icon>
            </div>
            <div class="summary-content">
              <div class="summary-label">本月消耗</div>
              <div class="summary-value">{{ monthSpent }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 筛选条件 -->
      <el-card class="filter-card" shadow="hover">
        <div class="filter-group">
          <el-select v-model="selectedType" placeholder="筛选类型" clearable @change="loadRecords(1)">
            <el-option label="全部类型" value="" />
            <el-option label="订单获得" value="1" />
            <el-option label="评价获得" value="2" />
            <el-option label="签到获得" value="3" />
            <el-option label="系统赠送" value="4" />
            <el-option label="兑换消耗" value="5" />
            <el-option label="退款扣除" value="6" />
          </el-select>
          <el-date-picker
            v-model="selectedDate"
            type="month"
            placeholder="选择月份"
            @change="loadRecords(1)"
            format="YYYY-MM"
            value-format="YYYY-MM"
          />
          <el-button type="primary" @click="loadRecords(1)">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </el-card>

      <!-- 积分记录列表 -->
      <el-card class="records-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="card-title">积分变动记录</span>
          </div>
        </template>

        <el-table v-if="records.length > 0" :data="records" stripe style="width: 100%">
          <el-table-column prop="createTime" label="时间" width="180" sortable>
            <template #default="{ row }">
              <span>{{ formatDate(row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="getTypeTagType(row.type)">{{ getTypeName(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="变动" width="100">
            <template #default="{ row }">
              <span :class="{ 'positive': row.pointsChange > 0, 'negative': row.pointsChange < 0 }">
                {{ row.pointsChange > 0 ? '+' : '' }}{{ row.pointsChange }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="beforePoints" label="变动前" width="100" />
          <el-table-column prop="afterPoints" label="变动后" width="100" />
        </el-table>

        <el-empty v-else description="暂无数据" />

        <!-- 分页 -->
        <el-pagination
          v-if="total > 0"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          class="pagination"
        />
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Coin, Plus, Minus, ArrowLeft } from '@element-plus/icons-vue'
import Cookies from 'js-cookie'
import { getPointsRecords, getUserInfo } from '@/api/manager'

const router = useRouter()

// 返回上一页
const goBack = () => {
  router.go(-1)
}

// 数据
const records = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentPoints = ref(0)
const monthEarned = ref(0)
const monthSpent = ref(0)

// 监听分页变化
watch(currentPage, (newPage) => {
  loadRecords(newPage)
})

watch(pageSize, () => {
  loadRecords(1)
})

// 筛选条件
const selectedType = ref('')
const selectedDate = ref('')

// 积分类型映射
const typeMap = {
  1: '订单获得',
  2: '评价获得',
  3: '签到获得',
  4: '系统赠送',
  5: '兑换消耗',
  6: '退款扣除'
}

// 获取类型名称
const getTypeName = (type) => {
  return typeMap[type] || '未知'
}

// 获取标签类型
const getTypeTagType = (type) => {
  if (type === 1 || type === 2 || type === 3 || type === 4) return 'success'
  if (type === 5 || type === 6) return 'danger'
  return 'info'
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// 加载积分记录
const loadRecords = async (page = 1) => {
  try {
    const adminInfo = Cookies.get('admin_info')
    if (!adminInfo) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    currentPage.value = page

    // 传递筛选参数
    const typeParam = selectedType.value !== '' ? parseInt(selectedType.value) : null
    const monthParam = selectedDate.value || null

    const response = await getPointsRecords(page, pageSize.value, typeParam, monthParam)
    if (response.data && response.data.success) {
      const data = response.data.data
      records.value = data.records?.records || []
      total.value = data.total || 0
      currentPoints.value = data.currentPoints || 0
      monthEarned.value = data.monthEarned || 0
      monthSpent.value = data.monthSpent || 0
    } else {
      ElMessage.error('加载积分记录失败')
    }
  } catch (error) {
    console.error('加载积分记录失败:', error)
    ElMessage.error('加载积分记录失败')
  }
}

// 重置筛选条件
const resetFilters = () => {
  selectedType.value = ''
  selectedDate.value = ''
  loadRecords(1)
}

// 组件挂载时加载数据
onMounted(() => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  loadRecords(1)
})
</script>

<style scoped>
.points-records-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4edf5 100%);
  padding: 20px;
}

.back-header {
  margin-bottom: 20px;
}

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
}

.page-header {
  max-width: 1200px;
  margin: 0 auto 30px;
  text-align: center;
  color: white;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.page-subtitle {
  font-size: 14px;
  opacity: 0.8;
}

.points-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.points-summary {
  border-radius: 12px;
  overflow: hidden;
}

.summary-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.summary-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.summary-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
}

.summary-icon.received {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
}

.summary-icon.spent {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
}

.summary-content {
  flex: 1;
}

.summary-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.summary-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.filter-card {
  border-radius: 12px;
  overflow: hidden;
}

.filter-group {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  align-items: center;
}

.filter-group > * {
  flex: 1;
  min-width: 150px;
}

.records-card {
  border-radius: 12px;
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.positive {
  color: #67c23a;
  font-weight: 600;
}

.negative {
  color: #f56c6c;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .points-records-page {
    padding: 10px;
  }

  .page-title {
    font-size: 24px;
  }

  .summary-grid {
    grid-template-columns: 1fr;
  }

  .filter-group {
    flex-direction: column;
  }

  .filter-group > * {
    width: 100%;
  }
}
</style>
