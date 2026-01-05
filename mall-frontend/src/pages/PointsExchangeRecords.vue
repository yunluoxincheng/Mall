<template>
  <div class="points-exchange-records-page">
    <!-- 返回按钮 -->
    <div class="back-header">
      <el-button type="primary" plain @click="goBack" class="back-btn">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">兑换记录</h1>
      <p class="page-subtitle">查看您的积分兑换历史</p>
    </div>

    <div class="records-container">
      <!-- 筛选条件 -->
      <el-card class="filter-card" shadow="hover">
        <div class="filter-group">
          <el-select v-model="selectedStatus" placeholder="筛选状态" clearable @change="loadRecords(1)">
            <el-option label="全部状态" value="" />
            <el-option label="待发货" value="0" />
            <el-option label="已发货" value="1" />
            <el-option label="已完成" value="2" />
          </el-select>
          <el-button type="primary" @click="loadRecords(1)">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </el-card>

      <!-- 兑换记录列表 -->
      <el-card class="records-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span class="card-title">兑换记录</span>
          </div>
        </template>

        <el-table v-if="records.length > 0" :data="records" stripe style="width: 100%">
          <el-table-column prop="exchangeNo" label="兑换单号" width="180" />
          <el-table-column prop="productName" label="商品名称" min-width="150" />
          <el-table-column label="兑换积分" width="100">
            <template #default="{ row }">
              <span class="points-value">{{ row.pointsUsed }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTagType(row.status)">{{ row.statusText }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="兑换时间" width="180">
            <template #default="{ row }">
              <span>{{ formatDate(row.createTime) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" @click="viewDetail(row)">查看详情</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-else description="暂无兑换记录" />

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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="兑换详情" width="600px">
      <div v-if="currentRecord" class="detail-content">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="兑换单号">{{ currentRecord.exchangeNo }}</el-descriptions-item>
          <el-descriptions-item label="商品名称">{{ currentRecord.productName }}</el-descriptions-item>
          <el-descriptions-item label="使用积分">{{ currentRecord.pointsUsed }}</el-descriptions-item>
          <el-descriptions-item label="兑换状态">
            <el-tag :type="getStatusTagType(currentRecord.status)">{{ currentRecord.statusText }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="兑换时间">{{ formatDate(currentRecord.createTime) }}</el-descriptions-item>
          <el-descriptions-item v-if="currentRecord.receiverName" label="收货人">{{ currentRecord.receiverName }}</el-descriptions-item>
          <el-descriptions-item v-if="currentRecord.receiverPhone" label="联系电话">{{ currentRecord.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item v-if="currentRecord.receiverAddress" label="收货地址">{{ currentRecord.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item v-if="currentRecord.remark" label="备注">{{ currentRecord.remark }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import Cookies from 'js-cookie'
import { getPointsExchangeRecords } from '@/api/manager'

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
const selectedStatus = ref('')

// 详情对话框
const detailDialogVisible = ref(false)
const currentRecord = ref(null)

// 监听分页变化
watch(currentPage, (newPage) => {
  loadRecords(newPage)
})

watch(pageSize, () => {
  loadRecords(1)
})

// 获取状态标签类型
const getStatusTagType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'success'
    default: return 'info'
  }
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// 加载兑换记录
const loadRecords = async (page = 1) => {
  try {
    const adminInfo = Cookies.get('admin_info')
    if (!adminInfo) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }

    currentPage.value = page

    const response = await getPointsExchangeRecords(page, pageSize.value)
    if (response.data && response.data.success) {
      let items = response.data.data.records || []

      // 筛选
      if (selectedStatus.value !== '') {
        items = items.filter(r => r.status === parseInt(selectedStatus.value))
      }

      records.value = items
      total.value = response.data.data.total || 0
    } else {
      ElMessage.error('加载兑换记录失败')
    }
  } catch (error) {
    console.error('加载兑换记录失败:', error)
    ElMessage.error('加载兑换记录失败')
  }
}

// 查看详情
const viewDetail = (record) => {
  currentRecord.value = record
  detailDialogVisible.value = true
}

// 重置筛选条件
const resetFilters = () => {
  selectedStatus.value = ''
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
.points-exchange-records-page {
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

.records-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.points-value {
  color: #ff6a00;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.detail-content {
  padding: 10px 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .points-exchange-records-page {
    padding: 10px;
  }

  .page-title {
    font-size: 24px;
  }

  .filter-group {
    flex-direction: column;
  }

  .filter-group > * {
    width: 100%;
  }
}
</style>
