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

      <el-menu-item index="points-exchange" class="menu-item">
        <el-icon><Coin /></el-icon>
        <span>积分兑换管理</span>
      </el-menu-item>

      <el-menu-item index="users" class="menu-item">
        <el-icon><User /></el-icon>
        <span>用户管理</span>
      </el-menu-item>

      <el-menu-item index="coupons" class="menu-item">
        <el-icon><Ticket /></el-icon>
        <span>优惠券管理</span>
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

      <!-- 积分兑换订单管理页面 -->
      <div v-if="activeMenu === 'points-exchange'" class="content-page">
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
      </div>

      <!-- 优惠券管理页面 -->
      <div v-if="activeMenu === 'coupons'" class="content-page">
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  ArrowLeft,
  Setting,
  List,
  User,
  SwitchButton,
  Coin,
  Ticket,
  CircleCheckFilled,
  Select,
  TrendCharts,
  Plus
} from '@element-plus/icons-vue'
import axios from '@/axios'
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

// 菜单状态
const activeMenu = ref('orders')

// 页面标题
const pageTitle = computed(() => {
  if (activeMenu.value === 'orders') return '订单管理'
  if (activeMenu.value === 'users') return '用户管理'
  if (activeMenu.value === 'points-exchange') return '积分兑换订单管理'
  if (activeMenu.value === 'coupons') return '优惠券管理'
  return '后台管理'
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

// ==================== 积分兑换订单管理相关 ====================
const exchanges = ref([])
const exchangeLoading = ref(false)
const exchangeCurrentPage = ref(1)
const exchangePageSize = ref(10)
const exchangeTotal = ref(0)
const exchangeSearch = ref({
  exchangeNo: '',
  userId: '',
  productName: '',
  status: ''
})

const selectedExchange = ref(null)
const exchangeDetailVisible = ref(false)
const exchangeShipDialogVisible = ref(false)
const exchangeShipForm = ref({
  exchangeId: null,
  trackingNumber: ''
})

// ==================== 优惠券管理相关 ====================
const coupons = ref([])
const couponLoading = ref(false)
const couponCurrentPage = ref(1)
const couponPageSize = ref(10)
const couponTotal = ref(0)
const couponSearch = ref({
  name: '',
  type: null,
  status: null
})

const couponStatistics = ref({})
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

const couponUsageLogsVisible = ref(false)
const couponUsageLogs = ref([])
const couponLogsLoading = ref(false)
const couponLogsCurrentPage = ref(1)
const couponLogsPageSize = ref(10)
const couponLogsTotal = ref(0)
const currentCouponTemplateId = ref(null)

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
    } else if (key === 'points-exchange' && exchanges.value.length === 0) {
      loadExchanges(1)
    } else if (key === 'coupons' && coupons.value.length === 0) {
      loadCoupons(1)
      loadCouponStatistics()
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

// ==================== 积分兑换订单管理方法 ====================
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

const resetExchangeSearch = () => {
  exchangeSearch.value = {
    exchangeNo: '',
    userId: '',
    productName: '',
    status: ''
  }
  loadExchanges(1)
}

const getExchangeStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'success'
    default: return 'info'
  }
}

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

const openExchangeShipDialog = (row) => {
  exchangeShipForm.value = {
    exchangeId: row.id,
    trackingNumber: ''
  }
  exchangeShipDialogVisible.value = true
}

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

// ==================== 优惠券管理方法 ====================
const getCouponTypeName = (type) => {
  const typeMap = {
    1: '固定金额',
    2: '百分比折扣',
    3: '新人专享',
    4: '会员专属'
  }
  return typeMap[type] || '未知'
}

const getCouponTypeTagType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger'
  }
  return typeMap[type] || 'info'
}

const formatCouponDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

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

const resetCouponSearch = () => {
  couponSearch.value = {
    name: '',
    type: null,
    status: null
  }
  loadCoupons(1)
}

const openCouponCreateDialog = () => {
  couponDialogMode.value = 'create'
  couponDialogVisible.value = true
  resetCouponForm()
}

const openCouponEditDialog = (row) => {
  couponDialogMode.value = 'edit'
  couponDialogVisible.value = true
  couponFormData.value = { ...row }

  // 设置有效期类型
  if (row.validDays && row.validDays > 0) {
    couponValidityType.value = 'relative'
  } else {
    couponValidityType.value = 'fixed'
    // 确保两个时间都存在才设置 dateRange
    if (row.startTime && row.endTime) {
      couponFormData.value.dateRange = [row.startTime, row.endTime]
    } else {
      couponFormData.value.dateRange = []
    }
  }
}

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

const viewCouponUsageLogs = (row) => {
  currentCouponTemplateId.value = row.id
  couponUsageLogsVisible.value = true
  loadCouponUsageLogs()
}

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

.back-btn {
  border-radius: 50px !important;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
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
.user-list-card,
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

.points-value {
  color: #ff6a00;
  font-weight: 600;
}

/* 优惠券统计卡片 */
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

/* 优惠券表格 */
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

/* 详情对话框 */
.order-detail,
.user-detail {
  padding: 20px 0;
}

.detail-content {
  padding: 10px 0;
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
