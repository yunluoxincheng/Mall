<template>
  <div class="admin-order-management">
    <!-- 顶部导航 -->
    <div class="admin-header">
      <div class="admin-header-content">
        <div class="header-left">
          <el-button @click="goBack" class="back-btn" text>
            <el-icon :size="20"><ArrowLeft /></el-icon>
            <span>返回个人中心</span>
          </el-button>
        </div>
        <h1 class="page-title">订单管理</h1>
        <div class="header-right"></div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <el-card class="search-card" shadow="hover">
      <div class="search-form">
        <el-input
          v-model="searchForm.orderNo"
          placeholder="订单号"
          class="form-item"
          clearable
        />
        <el-input
          v-model="searchForm.userId"
          placeholder="用户ID"
          class="form-item"
          type="number"
          clearable
        />
        <el-select
          v-model="searchForm.status"
          placeholder="订单状态"
          class="form-item"
          clearable
        >
          <el-option label="待支付" :value="0" />
          <el-option label="已支付" :value="1" />
          <el-option label="已发货" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="4" />
        </el-select>
        <el-button type="primary" @click="loadOrders(1)">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </el-card>

    <!-- 订单列表 -->
    <el-card class="order-list-card" shadow="hover">
      <div class="card-header">
        <span class="card-title">订单列表</span>
        <span class="total-count">共 {{ total }} 个订单</span>
      </div>

      <el-table
        :data="orders"
        stripe
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="id" label="订单ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" min-width="150" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="payAmount" label="支付金额" width="100">
          <template #default="{ row }">
            ¥{{ row.payAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              text
              @click="viewDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              type="success"
              size="small"
              text
              v-if="row.status === 1"
              @click="handleShip(row)"
            >
              发货
            </el-button>
            <el-button
              type="primary"
              size="small"
              text
              v-if="row.status === 2"
              @click="handleComplete(row)"
            >
              完成订单
            </el-button>
            <el-button
              type="danger"
              size="small"
              text
              v-if="row.status === 0"
              @click="handleCancel(row)"
            >
              取消订单
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-if="total > 0"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @update:current-page="(page) => loadOrders(page)"
        @update:page-size="() => loadOrders(1)"
        class="pagination"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="800px"
    >
      <div v-if="selectedOrder" class="order-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">订单号：</span>
              <span class="value">{{ selectedOrder.orderNo }}</span>
            </div>
            <div class="info-item">
              <span class="label">用户：</span>
              <span class="value">{{ selectedOrder.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">状态：</span>
              <el-tag :type="getStatusType(selectedOrder.status)">
                {{ getStatusText(selectedOrder.status) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ selectedOrder.createTime }}</span>
            </div>
          </div>
        </div>

        <!-- 收货信息 -->
        <div class="detail-section">
          <h4 class="section-title">收货信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">收货人：</span>
              <span class="value">{{ selectedOrder.receiverName }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话：</span>
              <span class="value">{{ selectedOrder.receiverPhone }}</span>
            </div>
            <div class="info-item full-width">
              <span class="label">收货地址：</span>
              <span class="value">{{ selectedOrder.receiverAddress }}</span>
            </div>
          </div>
        </div>

        <!-- 订单商品 -->
        <div class="detail-section">
          <h4 class="section-title">订单商品</h4>
          <el-table :data="selectedOrder.items" stripe style="width: 100%">
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="price" label="单价" width="100" />
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column prop="subtotal" label="小计" width="100">
              <template #default="{ row }">
                ¥{{ row.subtotal }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 金额信息 -->
        <div class="detail-section">
          <h4 class="section-title">金额信息</h4>
          <div class="amount-info">
            <div class="amount-row">
              <span>支付金额：</span>
              <span class="amount">¥{{ selectedOrder.payAmount }}</span>
            </div>
            <div class="amount-row">
              <span>总金额：</span>
              <span class="amount">¥{{ selectedOrder.totalAmount }}</span>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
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

// 数据
const orders = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 搜索表单
const searchForm = ref({
  orderNo: '',
  userId: '',
  status: null
})

// 详情对话框
const detailDialogVisible = ref(false)
const selectedOrder = ref(null)

// 返回个人中心
const goBack = () => {
  router.push('/profile')
}

// 加载订单列表
const loadOrders = async (page = 1) => {
  loading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: pageSize.value,
      orderNo: searchForm.value.orderNo || undefined,
      userId: searchForm.value.userId ? parseInt(searchForm.value.userId) : undefined,
      status: searchForm.value.status
    }

    // 移除 undefined 参数
    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await axios.get('/admin/orders', { params })
    if (response.data && response.data.success) {
      const data = response.data.data
      orders.value = data.records || []
      total.value = data.total || 0
      currentPage.value = page
    }
  } catch (err) {
    console.error('加载订单失败:', err)
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

// 重置搜索条件
const resetSearch = () => {
  searchForm.value = {
    orderNo: '',
    userId: '',
    status: null
  }
  loadOrders(1)
}

// 查看详情
const viewDetail = async (order) => {
  try {
    const response = await axios.get(`/admin/orders/${order.id}`)
    if (response.data && response.data.success) {
      selectedOrder.value = response.data.data
      detailDialogVisible.value = true
    }
  } catch (err) {
    console.error('获取订单详情失败:', err)
    ElMessage.error('获取订单详情失败')
  }
}

// 确认已发货
const handleShip = (order) => {
  ElMessageBox.confirm(
    `确认订单 ${order.orderNo} 已发货？`,
    '确认发货',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await axios.put(`/admin/orders/${order.id}/status`, null, {
        params: { status: 2 }
      })
      ElMessage.success('订单已发货')
      loadOrders(currentPage.value)
      detailDialogVisible.value = false
    } catch (err) {
      console.error('更新订单状态失败:', err)
      ElMessage.error('更新订单状态失败')
    }
  }).catch(() => {})
}

// 完成订单
const handleComplete = (order) => {
  ElMessageBox.confirm(
    `确认订单 ${order.orderNo} 已完成？`,
    '完成订单',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await axios.put(`/admin/orders/${order.id}/status`, null, {
        params: { status: 3 }
      })
      ElMessage.success('订单已完成')
      loadOrders(currentPage.value)
      detailDialogVisible.value = false
    } catch (err) {
      console.error('更新订单状态失败:', err)
      ElMessage.error('更新订单状态失败')
    }
  }).catch(() => {})
}

// 取消订单
const handleCancel = (order) => {
  ElMessageBox.confirm(
    `确认取消订单 ${order.orderNo}？`,
    '取消订单',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await axios.put(`/admin/orders/${order.id}/cancel`)
      ElMessage.success('订单已取消')
      loadOrders(currentPage.value)
    } catch (err) {
      console.error('取消订单失败:', err)
      ElMessage.error('取消订单失败')
    }
  }).catch(() => {})
}

// 获取状态文字
const getStatusText = (status) => {
  const statusMap = {
    0: '待支付',
    1: '已支付',
    2: '已发货',
    3: '已完成',
    4: '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'success',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

// 页面加载
onMounted(() => {
  loadOrders(1)
})
</script>

<style scoped>
.admin-order-management {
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

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.order-detail {
  padding: 20px 0;
}

.detail-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f0f0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.info-item {
  display: flex;
  gap: 8px;
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.label {
  font-weight: 600;
  color: #606266;
  min-width: 100px;
}

.value {
  color: #303133;
  flex: 1;
  word-break: break-all;
}

.amount-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 4px;
}

.amount {
  font-weight: 600;
  color: #f56c6c;
  font-size: 16px;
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
