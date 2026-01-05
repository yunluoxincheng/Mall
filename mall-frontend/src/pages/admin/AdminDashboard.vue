<template>
  <div class="admin-dashboard">
    <!-- 左侧菜单栏 -->
    <el-menu
      :default-active="activeMenu"
      class="admin-menu"
      @select="handleMenuSelect"
    >
      <div class="menu-header">
        <el-icon :size="24"><Setting /></el-icon>
        <span class="menu-title">后台管理</span>
      </div>

      <el-menu-item index="orders" class="menu-item">
        <el-icon><List /></el-icon>
        <span>订单管理</span>
      </el-menu-item>

      <el-menu-item index="users" class="menu-item">
        <el-icon><User /></el-icon>
        <span>用户管理</span>
      </el-menu-item>

      <el-divider />

      <el-menu-item index="exit" class="menu-item exit-item">
        <el-icon><SwitchButton /></el-icon>
        <span>返回首页</span>
      </el-menu-item>
    </el-menu>

    <!-- 右侧内容区域 -->
    <div class="admin-content">
      <!-- 顶部导航栏 -->
      <div class="admin-header">
        <h1 class="page-title">{{ pageTitle }}</h1>
        <el-button type="primary" plain @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
      </div>

      <!-- 订单管理页面 -->
      <div v-if="activeMenu === 'orders'" class="content-page">
        <!-- 筛选条件 -->
        <el-card class="search-card" shadow="hover">
          <div class="search-form">
            <el-input
              v-model="orderSearch.orderNo"
              placeholder="订单号"
              class="form-item"
              clearable
            />
            <el-input
              v-model="orderSearch.userId"
              placeholder="用户ID"
              class="form-item"
              type="number"
              clearable
            />
            <el-select
              v-model="orderSearch.status"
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
            <el-button @click="resetOrderSearch">重置</el-button>
          </div>
        </el-card>

        <!-- 订单列表 -->
        <el-card class="order-list-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">订单列表</span>
            <span class="total-count">共 {{ orderTotal }} 个订单</span>
          </div>

          <el-table
            :data="orders"
            stripe
            style="width: 100%"
            v-loading="orderLoading"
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
                  @click="viewOrderDetail(row)"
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
                  type="danger"
                  size="small"
                  text
                  v-if="row.status === 0"
                  @click="handleCancel(row)"
                >
                  取消
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-if="orderTotal > 0"
            v-model:current-page="orderCurrentPage"
            v-model:page-size="orderPageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="orderTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @update:current-page="(page) => loadOrders(page)"
            @update:page-size="() => loadOrders(1)"
            class="pagination"
          />
        </el-card>
      </div>

      <!-- 用户管理页面 -->
      <div v-if="activeMenu === 'users'" class="content-page">
        <!-- 筛选条件 -->
        <el-card class="search-card" shadow="hover">
          <div class="search-form">
            <el-input
              v-model="userSearch.username"
              placeholder="用户名"
              class="form-item"
              clearable
            />
            <el-input
              v-model="userSearch.nickname"
              placeholder="昵称"
              class="form-item"
              clearable
            />
            <el-input
              v-model="userSearch.phone"
              placeholder="电话"
              class="form-item"
              clearable
            />
            <el-button type="primary" @click="loadUsers(1)">查询</el-button>
            <el-button @click="resetUserSearch">重置</el-button>
          </div>
        </el-card>

        <!-- 用户列表 -->
        <el-card class="user-list-card" shadow="hover">
          <div class="card-header">
            <span class="card-title">用户列表</span>
            <span class="total-count">共 {{ userTotal }} 个用户</span>
          </div>

          <el-table
            :data="users"
            stripe
            style="width: 100%"
            v-loading="userLoading"
          >
            <el-table-column prop="id" label="用户ID" width="80" />
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="nickname" label="昵称" width="120" />
            <el-table-column prop="phone" label="电话" width="130" />
            <el-table-column prop="email" label="邮箱" min-width="150" />
            <el-table-column label="会员等级" width="100">
              <template #default="{ row }">
                <el-tag v-if="row.level" type="warning">
                  {{ getMemberLevelName(row.level) }}
                </el-tag>
                <span v-else>普通会员</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="注册时间" width="180" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="{ row }">
                <el-button
                  type="primary"
                  size="small"
                  text
                  @click="viewUserDetail(row)"
                >
                  详情
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <!-- 分页 -->
          <el-pagination
            v-if="userTotal > 0"
            v-model:current-page="userCurrentPage"
            v-model:page-size="userPageSize"
            :page-sizes="[10, 20, 50, 100]"
            :total="userTotal"
            layout="total, sizes, prev, pager, next, jumper"
            @update:current-page="(page) => loadUsers(page)"
            @update:page-size="() => loadUsers(1)"
            class="pagination"
          />
        </el-card>
      </div>
    </div>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="orderDetailVisible"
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
        <el-button @click="orderDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 用户详情对话框 -->
    <el-dialog
      v-model="userDetailVisible"
      title="用户详情"
      width="700px"
    >
      <div v-if="selectedUser" class="user-detail">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h4 class="section-title">基本信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">用户ID：</span>
              <span class="value">{{ selectedUser.id }}</span>
            </div>
            <div class="info-item">
              <span class="label">用户名：</span>
              <span class="value">{{ selectedUser.username }}</span>
            </div>
            <div class="info-item">
              <span class="label">昵称：</span>
              <span class="value">{{ selectedUser.nickname }}</span>
            </div>
            <div class="info-item">
              <span class="label">注册时间：</span>
              <span class="value">{{ selectedUser.createTime }}</span>
            </div>
          </div>
        </div>

        <!-- 联系信息 -->
        <div class="detail-section">
          <h4 class="section-title">联系信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">电话：</span>
              <span class="value">{{ selectedUser.phone || '未填写' }}</span>
            </div>
            <div class="info-item">
              <span class="label">邮箱：</span>
              <span class="value">{{ selectedUser.email || '未填写' }}</span>
            </div>
          </div>
        </div>

        <!-- 账户信息 -->
        <div class="detail-section">
          <h4 class="section-title">账户信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">会员等级：</span>
              <span class="value">{{ getMemberLevelName(selectedUser.level) || '普通会员' }}</span>
            </div>
            <div class="info-item">
              <span class="label">积分：</span>
              <span class="value">{{ selectedUser.points || 0 }}</span>
            </div>
            <div class="info-item full-width">
              <span class="label">账户状态：</span>
              <el-tag :type="selectedUser.deleted === 0 ? 'success' : 'danger'">
                {{ selectedUser.deleted === 0 ? '正常' : '已禁用' }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="userDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Setting,
  List,
  User,
  SwitchButton
} from '@element-plus/icons-vue'
import axios from '@/axios'

const router = useRouter()

// 菜单状态
const activeMenu = ref('orders')

// 页面标题
const pageTitle = computed(() => {
  return activeMenu.value === 'orders' ? '订单管理' : '用户管理'
})

// ==================== 订单管理相关 ====================
const orders = ref([])
const orderLoading = ref(false)
const orderCurrentPage = ref(1)
const orderPageSize = ref(10)
const orderTotal = ref(0)
const orderSearch = ref({
  orderNo: '',
  userId: '',
  status: null
})

const selectedOrder = ref(null)
const orderDetailVisible = ref(false)

// ==================== 用户管理相关 ====================
const users = ref([])
const userLoading = ref(false)
const userCurrentPage = ref(1)
const userPageSize = ref(10)
const userTotal = ref(0)
const userSearch = ref({
  username: '',
  nickname: '',
  phone: ''
})

const selectedUser = ref(null)
const userDetailVisible = ref(false)

// ==================== 菜单方法 ====================
const handleMenuSelect = (key) => {
  if (key === 'exit') {
    goBack()
  } else {
    activeMenu.value = key
    if (key === 'orders' && orders.value.length === 0) {
      loadOrders(1)
    } else if (key === 'users' && users.value.length === 0) {
      loadUsers(1)
    }
  }
}

// ==================== 订单管理方法 ====================
const loadOrders = async (page = 1) => {
  orderLoading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: orderPageSize.value,
      orderNo: orderSearch.value.orderNo || undefined,
      userId: orderSearch.value.userId ? parseInt(orderSearch.value.userId) : undefined,
      status: orderSearch.value.status
    }

    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await axios.get('/admin/orders', { params })
    if (response.data && response.data.success) {
      const data = response.data.data
      orders.value = data.records || []
      orderTotal.value = data.total || 0
      orderCurrentPage.value = page
    }
  } catch (err) {
    console.error('加载订单失败:', err)
    ElMessage.error('加载订单失败')
  } finally {
    orderLoading.value = false
  }
}

const resetOrderSearch = () => {
  orderSearch.value = {
    orderNo: '',
    userId: '',
    status: null
  }
  loadOrders(1)
}

const viewOrderDetail = async (order) => {
  try {
    const response = await axios.get(`/admin/orders/${order.id}`)
    if (response.data && response.data.success) {
      selectedOrder.value = response.data.data
      orderDetailVisible.value = true
    }
  } catch (err) {
    console.error('获取订单详情失败:', err)
    ElMessage.error('获取订单详情失败')
  }
}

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
      await axios.put(`/admin/orders/${order.id}/status?status=2`)
      ElMessage.success('订单已发货')
      loadOrders(orderCurrentPage.value)
      orderDetailVisible.value = false
    } catch (err) {
      console.error('Update order status failed:', err)
      ElMessage.error('Update order status failed')
    }
  }).catch(() => {})
}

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
      loadOrders(orderCurrentPage.value)
    } catch (err) {
      console.error('取消订单失败:', err)
      ElMessage.error('取消订单失败')
    }
  }).catch(() => {})
}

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

// ==================== 用户管理方法 ====================
const loadUsers = async (page = 1) => {
  userLoading.value = true
  try {
    const params = {
      pageNum: page,
      pageSize: userPageSize.value,
      username: userSearch.value.username || undefined,
      nickname: userSearch.value.nickname || undefined,
      phone: userSearch.value.phone || undefined
    }

    Object.keys(params).forEach(key => params[key] === undefined && delete params[key])

    const response = await axios.get('/admin/users', { params })
    if (response.data && response.data.success) {
      const data = response.data.data
      users.value = data.records || []
      userTotal.value = data.total || 0
      userCurrentPage.value = page
    }
  } catch (err) {
    console.error('加载用户失败:', err)
    ElMessage.error('加载用户失败')
  } finally {
    userLoading.value = false
  }
}

const resetUserSearch = () => {
  userSearch.value = {
    username: '',
    nickname: '',
    phone: ''
  }
  loadUsers(1)
}

const viewUserDetail = async (user) => {
  try {
    const response = await axios.get(`/admin/users/${user.id}`)
    if (response.data && response.data.success) {
      selectedUser.value = response.data.data
      userDetailVisible.value = true
    }
  } catch (err) {
    console.error('获取用户详情失败:', err)
    ElMessage.error('获取用户详情失败')
  }
}

const getMemberLevelName = (level) => {
  const levelMap = {
    1: '青铜会员',
    2: '白银会员',
    3: '黄金会员',
    4: '钻石会员'
  }
  return levelMap[level] || '普通会员'
}

// ==================== 通用方法 ====================
const goBack = () => {
  router.go(-1)
}

// 页面初始化
onMounted(() => {
  loadOrders(1)
})
</script>

<style scoped>
.admin-dashboard {
  display: flex;
  height: 100vh;
  background-color: #f5f7fa;
}

/* 左侧菜单栏 */
.admin-menu {
  width: 200px;
  height: 100vh;
  border-right: 1px solid #e4e7ed;
  overflow-y: auto;
  position: fixed;
  left: 0;
  top: 0;
}

.menu-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 20px 16px;
  border-bottom: 1px solid #e4e7ed;
  color: #409eff;
  font-weight: bold;
  font-size: 16px;
}

.menu-title {
  font-size: 14px;
  font-weight: 600;
}

.menu-item {
  color: #606266 !important;
  font-size: 14px;
}

.menu-item.exit-item {
  margin-top: 20px;
  color: #f56c6c !important;
}

:deep(.el-menu) {
  border: none;
}

/* 右侧内容区 */
.admin-content {
  margin-left: 200px;
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.page-title {
  margin: 0;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
}

.content-page {
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 搜索卡片 */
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

/* 列表卡片 */
.order-list-card,
.user-list-card {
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

/* 详情对话框 */
.order-detail,
.user-detail {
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

/* 响应式布局 */
@media (max-width: 1024px) {
  .admin-menu {
    width: 150px;
  }

  .admin-content {
    margin-left: 150px;
  }

  .menu-header {
    padding: 16px 12px;
  }

  .search-form {
    flex-direction: column;
  }

  .form-item {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .admin-menu {
    width: 100%;
    height: auto;
    position: static;
    border-right: none;
    border-bottom: 1px solid #e4e7ed;
    overflow: visible;
  }

  .admin-content {
    margin-left: 0;
    padding: 10px;
  }

  .admin-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
    padding: 12px;
  }

  .page-title {
    font-size: 18px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  :deep(.el-table) {
    font-size: 12px;
  }
}
</style>
