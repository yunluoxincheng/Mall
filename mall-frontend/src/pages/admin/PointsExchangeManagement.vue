<template>
  <div class="admin-points-exchange-management">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <div class="header-left">
          <el-button @click="goBack" class="back-btn" text>
            <el-icon :size="20"><ArrowLeft /></el-icon>
            <span>返回个人中心</span>
          </el-button>
        </div>
        <h1 class="page-title">积分兑换管理</h1>
        <div class="header-right"></div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-form">
        <el-input
          v-model="exchangeSearch.exchangeNo"
          placeholder="兑换单号"
          class="form-item"
          clearable
        />
        <el-input
          v-model="exchangeSearch.userId"
          placeholder="用户ID"
          class="form-item"
          type="number"
          clearable
        />
        <el-input
          v-model="exchangeSearch.productName"
          placeholder="商品名称"
          class="form-item"
          clearable
        />
        <el-select
          v-model="exchangeSearch.status"
          placeholder="兑换状态"
          class="form-item"
          clearable
        >
          <el-option label="待发货" :value="0" />
          <el-option label="已发货" :value="1" />
          <el-option label="已完成" :value="2" />
        </el-select>
        <el-button type="primary" @click="loadExchanges(1)">查询</el-button>
        <el-button @click="resetExchangeSearch">重置</el-button>
      </div>
    </el-card>

    <!-- 兑换列表 -->
    <el-card class="order-list-card" shadow="hover">
      <div class="card-header">
        <span class="card-title">兑换列表</span>
        <span class="total-count">共 {{ exchangeTotal }} 个兑换</span>
      </div>

      <el-table
        :data="exchanges"
        stripe
        style="width: 100%"
        v-loading="exchangeLoading"
      >
        <el-table-column prop="id" label="兑换ID" width="80" />
        <el-table-column prop="exchangeNo" label="兑换单号" min-width="150" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="pointsUsed" label="使用积分" width="100">
          <template #default="{ row }">
            <span class="points-value">{{ row.pointsUsed }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="兑换状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getExchangeStatusType(row.status)">
              {{ row.statusText }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="联系电话" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="viewExchangeDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="row.status === 0"
              type="success"
              size="small"
              text
              @click="openExchangeShipDialog(row)"
            >
              发货
            </el-button>
            <el-button
              v-if="row.status === 1"
              type="warning"
              size="small"
              text
              @click="completeExchange(row)"
            >
              完成
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="exchangeTotal > 0"
        v-model:current-page="exchangeCurrentPage"
        v-model:page-size="exchangePageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="exchangeTotal"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="(page) => loadExchanges(page)"
        @update:page-size="() => loadExchanges(1)"
        class="pagination"
      />
    </el-card>

    <!-- 兑换详情对话框 -->
    <el-dialog
      v-model="exchangeDetailVisible"
      title="兑换详情"
      width="700px"
    >
      <div v-if="selectedExchange" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="兑换单号" :span="2">{{ selectedExchange.exchangeNo }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ selectedExchange.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ selectedExchange.username }}</el-descriptions-item>
          <el-descriptions-item label="商品名称" :span="2">{{ selectedExchange.productName }}</el-descriptions-item>
          <el-descriptions-item label="使用积分">{{ selectedExchange.pointsUsed }}</el-descriptions-item>
          <el-descriptions-item label="兑换状态">
            <el-tag :type="getExchangeStatusType(selectedExchange.status)">
              {{ selectedExchange.statusText }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">{{ selectedExchange.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ selectedExchange.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ selectedExchange.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ selectedExchange.remark || '-' }}</el-descriptions-item>
          <el-descriptions-item label="物流单号">{{ selectedExchange.trackingNumber || '-' }}</el-descriptions-item>
          <el-descriptions-item label="发货时间">{{ selectedExchange.shipTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ selectedExchange.completeTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ selectedExchange.createTime }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="exchangeDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 兑换发货对话框 -->
    <el-dialog
      v-model="exchangeShipDialogVisible"
      title="发货"
      width="500px"
    >
      <el-form :model="exchangeShipForm" label-width="100px">
        <el-form-item label="物流单号">
          <el-input
            v-model="exchangeShipForm.trackingNumber"
            placeholder="请输入物流单号（可选）"
            clearable
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exchangeShipDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmExchangeShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import axios from '@/axios'

const router = useRouter()

// 兑换数据
const exchanges = ref([])
const exchangeLoading = ref(false)
const exchangeCurrentPage = ref(1)
const exchangePageSize = ref(10)
const exchangeTotal = ref(0)

// 搜索条件
const exchangeSearch = ref({
  exchangeNo: '',
  userId: '',
  productName: '',
  status: ''
})

// 详情相关
const selectedExchange = ref(null)
const exchangeDetailVisible = ref(false)

// 发货相关
const exchangeShipDialogVisible = ref(false)
const exchangeShipForm = ref({
  exchangeId: null,
  trackingNumber: ''
})

// 返回个人中心
const goBack = () => {
  router.push('/profile')
}

// 获取状态类型
const getExchangeStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'success'
    default: return 'info'
  }
}

// 加载兑换列表
const loadExchanges = async (page = 1) => {
  exchangeLoading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: exchangePageSize.value,
      ...exchangeSearch.value
    }
    // 移除空值
    Object.keys(params).forEach(key => {
      if (params[key] === '') {
        delete params[key]
      }
    })

    const response = await axios.get('/admin/points-exchange', { params })
    if (response.data && response.data.success) {
      exchanges.value = response.data.data.records || []
      exchangeTotal.value = response.data.data.total || 0
      exchangeCurrentPage.value = page
    }
  } catch (err) {
    console.error('加载兑换记录失败:', err)
    ElMessage.error('加载兑换记录失败')
  } finally {
    exchangeLoading.value = false
  }
}

// 重置搜索
const resetExchangeSearch = () => {
  exchangeSearch.value = {
    exchangeNo: '',
    userId: '',
    productName: '',
    status: ''
  }
  loadExchanges(1)
}

// 查看详情
const viewExchangeDetail = async (row) => {
  try {
    const response = await axios.get(`/admin/points-exchange/${row.id}`)
    if (response.data && response.data.success) {
      selectedExchange.value = response.data.data
      exchangeDetailVisible.value = true
    }
  } catch (err) {
    console.error('加载详情失败:', err)
    ElMessage.error('加载详情失败')
  }
}

// 打开发货对话框
const openExchangeShipDialog = (row) => {
  exchangeShipForm.value = {
    exchangeId: row.id,
    trackingNumber: ''
  }
  exchangeShipDialogVisible.value = true
}

// 确认发货
const confirmExchangeShip = async () => {
  try {
    await axios.put('/admin/points-exchange/ship', exchangeShipForm.value)
    ElMessage.success('发货成功')
    exchangeShipDialogVisible.value = false
    loadExchanges(exchangeCurrentPage.value)
  } catch (err) {
    console.error('发货失败:', err)
    ElMessage.error('发货失败：' + (err.response?.data?.message || err.message))
  }
}

// 完成兑换
const completeExchange = async (row) => {
  try {
    await ElMessageBox.confirm('确认完成该兑换订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.put(`/admin/points-exchange/${row.id}/complete`)
    ElMessage.success('订单已完成')
    loadExchanges(exchangeCurrentPage.value)
  } catch (err) {
    if (err !== 'cancel') {
      console.error('完成订单失败:', err)
      ElMessage.error('完成订单失败')
    }
  }
}

// 页面初始化
onMounted(() => {
  loadExchanges(1)
})
</script>

<style scoped>
.admin-points-exchange-management {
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

.order-list-card {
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

.points-value {
  color: #ff6a00;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.detail-content {
  padding: 10px 0;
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
}
</style>
