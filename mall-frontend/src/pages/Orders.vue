<template>
  <div class="orders-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="goToHome">
          <el-icon :size="28"><ShoppingBag /></el-icon>
          <span>电子商城</span>
        </div>
        <el-menu
          mode="horizontal"
          :ellipsis="false"
          class="nav-menu"
          :default-active="activeMenu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="home">首页</el-menu-item>
          <el-menu-item index="cart">购物车</el-menu-item>
          <el-menu-item index="orders">订单</el-menu-item>
          <el-menu-item index="profile">我的</el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 订单内容 -->
    <div class="orders-content">
      <div class="orders-header">
        <h2>我的订单</h2>
      </div>

      <!-- 订单状态标签 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="order-tabs">
        <el-tab-pane label="全部订单" name="all"></el-tab-pane>
        <el-tab-pane label="待付款" name="pending"></el-tab-pane>
        <el-tab-pane label="待发货" name="paid"></el-tab-pane>
        <el-tab-pane label="待收货" name="shipped"></el-tab-pane>
        <el-tab-pane label="已完成" name="completed"></el-tab-pane>
        <el-tab-pane label="已取消" name="cancelled"></el-tab-pane>
        <el-tab-pane label="兑换记录" name="exchange"></el-tab-pane>
      </el-tabs>

      <!-- 空订单提示 -->
      <el-empty v-if="activeTab === 'exchange' ? exchangeRecords.length === 0 : filteredOrders.length === 0" :description="activeTab === 'exchange' ? '暂无兑换记录' : '暂无订单'">
        <el-button type="primary" @click="activeTab === 'exchange' ? goToExchange() : goToHome()">
          {{ activeTab === 'exchange' ? '去兑换' : '去购物' }}
        </el-button>
      </el-empty>

      <!-- 兑换记录列表 -->
      <div v-if="activeTab === 'exchange' && exchangeRecords.length > 0" class="orders-list">
        <div v-for="record in exchangeRecords" :key="record.id" class="order-card">
          <!-- 订单头部 -->
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">兑换单号: {{ record.exchangeNo }}</span>
              <span class="order-time">{{ formatDate(record.createTime) }}</span>
            </div>
            <el-tag :type="getExchangeStatusType(record.status)" size="large">
              {{ record.statusText }}
            </el-tag>
          </div>

          <!-- 兑换商品信息 -->
          <div class="order-items">
            <div class="order-item">
              <el-image
                :src="record.productImage || '/default-product.jpg'"
                fit="cover"
                class="item-image"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="item-info">
                <h4>{{ record.productName }}</h4>
                <p class="item-spec">使用积分: <span class="points-value">{{ record.pointsUsed }}</span></p>
              </div>
            </div>
          </div>

          <!-- 收货信息（实物商品） -->
          <div v-if="record.receiverName" class="order-shipping">
            <div class="shipping-info">
              <span>收货人: {{ record.receiverName }}</span>
              <span>联系电话: {{ record.receiverPhone }}</span>
            </div>
            <div class="shipping-address">
              收货地址: {{ record.receiverAddress }}
            </div>
          </div>
        </div>
      </div>

      <!-- 订单列表 -->
      <div v-else-if="activeTab !== 'exchange' && filteredOrders.length > 0" class="orders-list">
        <div v-for="order in filteredOrders" :key="order.id" class="order-card">
          <!-- 订单头部 -->
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号: {{ order.orderNo }}</span>
              <span class="order-time">{{ order.createTime }}</span>
            </div>
            <el-tag :type="getStatusType(order.status)" size="large">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>

          <!-- 订单商品列表 -->
          <div class="order-items">
            <div v-for="item in order.items" :key="item.id" class="order-item">
              <el-image 
                :src="item.image" 
                fit="cover"
                class="item-image"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="item-info">
                <h4>{{ item.name }}</h4>
                <p class="item-spec" v-if="item.spec">{{ item.spec }}</p>
                <div class="item-price-quantity">
                  <span class="price">¥{{ item.price }}</span>
                  <span class="quantity">x{{ item.quantity }}</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 订单金额 -->
          <div class="order-amount">
            <div class="amount-detail">
              <span>商品金额：¥{{ order.goodsAmount }}</span>
              <span>运费：¥{{ order.shippingFee }}</span>
            </div>
            <div class="total-amount">
              <span class="label">实付款：</span>
              <span class="amount">¥{{ order.totalAmount }}</span>
            </div>
          </div>

          <!-- 订单操作 -->
          <div class="order-actions">
            <el-button size="small" @click="viewOrderDetail(order)">查看详情</el-button>
            
            <template v-if="order.status === 'pending'">
              <el-button type="primary" size="small" @click="handlePay(order)">立即付款</el-button>
              <el-button size="small" @click="handleCancel(order)">取消订单</el-button>
            </template>
            
            <template v-else-if="order.status === 'shipped'">
              <el-button type="success" size="small" @click="handleConfirmReceipt(order)">确认收货</el-button>
            </template>
            
            <template v-else-if="order.status === 'completed'">
              <el-button size="small" @click="handleReview(order)">评价</el-button>
              <el-button size="small" @click="handleBuyAgain(order)">再次购买</el-button>
            </template>
            
            <template v-else-if="order.status === 'paid'">
              <el-button size="small" @click="handleRemind(order)">提醒发货</el-button>
            </template>
            
            <el-button 
              v-if="order.status === 'cancelled' || order.status === 'completed'" 
              size="small" 
              type="danger"
              text
              @click="handleDelete(order)"
            >
              删除订单
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination" v-if="filteredOrders.length > 0">
        <el-pagination
          background
          layout="prev, pager, next, total"
          :total="filteredOrders.length"
          :page-size="10"
          @current-change="handlePageChange"
        />
      </div>
    </div>
    
    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-if="currentOrder" class="order-detail">
        <!-- 订单基本信息 -->
        <div class="detail-section">
          <h4 class="section-title">订单信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">订单编号：</span>
              <span class="value">{{ currentOrder.orderNo }}</span>
            </div>
            <div class="info-item">
              <span class="label">订单状态：</span>
              <el-tag :type="getStatusType(currentOrder.status)">
                {{ getStatusText(currentOrder.status) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">创建时间：</span>
              <span class="value">{{ currentOrder.createTime }}</span>
            </div>
            <div class="info-item" v-if="currentOrder.payTime">
              <span class="label">支付时间：</span>
              <span class="value">{{ currentOrder.payTime }}</span>
            </div>
            <div class="info-item" v-if="currentOrder.paymentMethod">
              <span class="label">支付方式：</span>
              <span class="value">{{ currentOrder.paymentMethod === 'online' ? '在线支付' : currentOrder.paymentMethod }}</span>
            </div>
          </div>
        </div>
        
        <!-- 收货信息 -->
        <div class="detail-section">
          <h4 class="section-title">收货信息</h4>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">收货人：</span>
              <span class="value">{{ currentOrder.receiverName }}</span>
            </div>
            <div class="info-item">
              <span class="label">联系电话：</span>
              <span class="value">{{ currentOrder.receiverPhone }}</span>
            </div>
            <div class="info-item full-width">
              <span class="label">收货地址：</span>
              <span class="value">{{ currentOrder.receiverAddress }}</span>
            </div>
            <div class="info-item full-width" v-if="currentOrder.remark">
              <span class="label">订单备注：</span>
              <span class="value">{{ currentOrder.remark }}</span>
            </div>
          </div>
        </div>
        
        <!-- 商品信息 -->
        <div class="detail-section">
          <h4 class="section-title">商品信息</h4>
          <div class="detail-items">
            <div v-for="item in currentOrder.items" :key="item.id" class="detail-item">
              <el-image 
                :src="item.image" 
                fit="cover"
                class="detail-item-image"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="detail-item-info">
                <h5>{{ item.name }}</h5>
                <p class="spec">{{ item.spec }}</p>
              </div>
              <div class="detail-item-price">¥{{ item.price }}</div>
              <div class="detail-item-quantity">x{{ item.quantity }}</div>
              <div class="detail-item-total">¥{{ item.totalPrice || (item.price * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>
        
        <!-- 金额信息 -->
        <div class="detail-section amount-section">
          <div class="amount-row">
            <span>商品总额：</span>
            <span>¥{{ currentOrder.goodsAmount }}</span>
          </div>
          <div class="amount-row">
            <span>运费：</span>
            <span>¥{{ currentOrder.shippingFee }}</span>
          </div>
          <div class="amount-row total">
            <span>实付款：</span>
            <span class="total-price">¥{{ currentOrder.totalAmount }}</span>
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="评价商品"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-if="reviewOrder" class="review-dialog-content">
        <div class="review-order-info">
          <span>订单号: {{ reviewOrder.orderNo }}</span>
        </div>

        <div class="review-items-list">
          <div
            v-for="(item, itemId) in reviewForm"
            :key="itemId"
            class="review-item-card"
          >
            <!-- 商品信息 -->
            <div class="review-product-info">
              <el-image
                :src="item.productImage"
                fit="cover"
                class="review-product-image"
              >
                <template #error>
                  <div class="image-error">
                    <el-icon><PictureFilled /></el-icon>
                  </div>
                </template>
              </el-image>
              <div class="review-product-name">{{ item.productName }}</div>
              <el-tag v-if="item.submitted" type="success" size="small">已评价</el-tag>
            </div>

            <!-- 评价表单 -->
            <div v-if="!item.submitted" class="review-form">
              <div class="review-rating">
                <span class="rating-label">评分：</span>
                <el-rate v-model="item.rating" :colors="['#F56C6C', '#F56C6C', '#F56C6C']" />
              </div>
              <div class="review-content">
                <el-input
                  v-model="item.content"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入评价内容（5-500字符）"
                  maxlength="500"
                  show-word-limit
                />
              </div>
            </div>

            <!-- 已评价显示 -->
            <div v-else class="review-submitted">
              <div class="submitted-rating">
                <span>评分：</span>
                <el-rate v-model="item.rating" disabled />
              </div>
              <div class="submitted-content">
                {{ item.content }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="review-dialog-footer">
          <el-button @click="cancelReview">取消</el-button>
          <el-button
            type="primary"
            :loading="reviewSubmitting"
            @click="submitReview"
          >
            提交评价
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 移动端底部导航栏 -->
    <div class="mobile-nav">
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'home' }" @click="handleMenuSelect('home')">
        <el-icon :size="22"><HomeFilled /></el-icon>
        <span>首页</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'cart' }" @click="handleMenuSelect('cart')">
        <el-icon :size="22"><ShoppingCart /></el-icon>
        <span>购物车</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'orders' }" @click="handleMenuSelect('orders')">
        <el-icon :size="22"><List /></el-icon>
        <span>订单</span>
      </div>
      <div class="mobile-nav-item" :class="{ active: activeMenu === 'profile' }" @click="handleMenuSelect('profile')">
        <el-icon :size="22"><User /></el-icon>
        <span>我的</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Cookies from 'js-cookie'
import {
  getOrderPage,
  cancelOrder as cancelOrderApi,
  payOrder as payOrderApi,
  confirmOrder as confirmOrderApi,
  deleteOrder as deleteOrderApi,
  getPointsExchangeRecords,
  createComment
} from '@/api/manager'
import { 
  ShoppingBag, 
  PictureFilled,
  HomeFilled,
  ShoppingCart,
  List,
  User
} from '@element-plus/icons-vue'

const router = useRouter()
const activeMenu = ref('orders')
const activeTab = ref('all')
const loading = ref(false)

// 订单详情对话框
const detailDialogVisible = ref(false)
const currentOrder = ref(null)

// 订单数据
const orders = ref([])

// 兑换记录数据
const exchangeRecords = ref([])

// Load exchange records data
const loadExchangeRecords = async () => {
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await getPointsExchangeRecords(1, 100)
    if (response.data && response.data.success) {
      exchangeRecords.value = response.data.data.records || []
    }
  } catch (err) {
    console.error('Failed to fetch exchange records:', err)
    ElMessage.error('获取兑换记录失败')
  } finally {
    loading.value = false
  }
}

// Load order data
const loadOrderData = async () => {
  // Check login status
  const adminInfo = Cookies.get('admin_info')
  if (!adminInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const response = await getOrderPage({
      page: 1,
      pageSize: 100
    })
    
    if (response.data && response.data.success) {
      const orderData = response.data.data
      orders.value = (orderData.records || []).map(order => {
        const mappedOrder = {
          id: order.id,
          orderNo: order.orderNo,
          status: mapOrderStatus(order.status),
          statusText: order.statusText,
          createTime: order.createTime,
          payTime: order.payTime,
          paymentMethod: order.paymentMethod,
          goodsAmount: order.totalAmount,
          shippingFee: 0,
          totalAmount: order.payAmount,
          receiverName: order.receiverName,
          receiverPhone: order.receiverPhone,
          receiverAddress: order.receiverAddress,
          remark: order.remark,
          items: (order.orderItems || []).map(item => ({
            id: item.id,
            productId: item.productId,
            name: item.productName,
            spec: item.spec || 'Default',
            price: item.productPrice,
            quantity: item.quantity,
            image: item.productImage,
            totalPrice: item.totalPrice
          }))
        }
        console.log(`Order ${order.orderNo}: backend status=${order.status}, mapped status=${mappedOrder.status}`)
        return mappedOrder
      })
    } else {
      ElMessage.error('获取订单列表失败')
    }
  } catch (err) {
    console.error('Failed to fetch orders:', err)
    if (err.response?.status === 401) {
      ElMessage.warning('登录已过期，请重新登录')
      router.push('/login')
    } else {
      ElMessage.error('获取订单失败：' + (err.response?.data?.message || err.message))
    }
  } finally {
    loading.value = false
  }
}

// 映射后端订单状态到前端
const mapOrderStatus = (status) => {
  const statusMap = {
    0: 'pending',    // 待付款
    1: 'paid',       // 待发货
    2: 'shipped',    // 待收货
    3: 'completed',  // 已完成
    4: 'cancelled'   // 已取消
  }
  return statusMap[status] || 'pending'
}

// 过滤订单
const filteredOrders = computed(() => {
  if (activeTab.value === 'all') {
    return orders.value
  }
  return orders.value.filter(order => order.status === activeTab.value)
})

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    pending: '待付款',
    paid: '待发货',
    shipped: '待收货',
    completed: '已完成',
    cancelled: '已取消'
  }
  return statusMap[status] || '未知状态'
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    pending: 'warning',
    paid: 'primary',
    shipped: 'info',
    completed: 'success',
    cancelled: 'info'
  }
  return typeMap[status] || 'info'
}

// 标签切换
const handleTabChange = (tab) => {
  console.log('切换标签:', tab)
  if (tab === 'exchange' && exchangeRecords.value.length === 0) {
    loadExchangeRecords()
  }
}

// 查看订单详情
const viewOrderDetail = (order) => {
  currentOrder.value = order
  detailDialogVisible.value = true
}

// Pay order
const handlePay = (order) => {
  ElMessageBox.confirm(
    `确认支付订单 ${order.orderNo}，金额 ¥${order.totalAmount}？`,
    '确认支付',
    {
      confirmButtonText: '确认支付',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await payOrderApi(order.id, 'online')
      order.status = 'paid' // Backend sets status to 1 (paid, waiting for admin to ship)
      ElMessage.success('支付成功！')
    } catch (err) {
      console.error('Payment failed:', err)
      ElMessage.error('支付失败')
    }
  }).catch(() => {
    // 取消支付
  })
}

// 取消订单
const handleCancel = (order) => {
  ElMessageBox.confirm(
    '确定要取消该订单吗？',
    '取消订单',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await cancelOrderApi(order.id)
      order.status = 'cancelled'
      ElMessage.success('订单已取消')
    } catch (err) {
      console.error('取消失败:', err)
      ElMessage.error('取消失败')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 确认接货
const handleConfirmReceipt = (order) => {
  ElMessageBox.confirm(
    '确认已收到货物吗？',
    '确认接货',
    {
      confirmButtonText: '确认接货',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await confirmOrderApi(order.id)
      order.status = 'completed'
      
      // 计算获得的积分（100元:10积分）
      const earnedPoints = Math.floor(order.totalAmount * 0.1)
      
      ElMessage.success({
        message: `确认接货成功！已获得${earnedPoints}积分`,
        duration: 3000
      })
    } catch (err) {
      console.error('确认接货失败:', err)
      ElMessage.error('确认接货失败')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 评价相关状态
const reviewDialogVisible = ref(false)
const reviewOrder = ref(null)
const reviewForm = ref({})
const reviewSubmitting = ref(false)

// 评价
const handleReview = (order) => {
  reviewOrder.value = order
  // 初始化每个商品的评价表单
  reviewForm.value = {}
  order.items.forEach(item => {
    reviewForm.value[item.id] = {
      orderId: order.id,
      productId: item.productId,
      productName: item.name,
      productImage: item.image,
      content: '',
      rating: 5,
      submitted: false
    }
  })
  reviewDialogVisible.value = true
}

// 提交评价
const submitReview = async () => {
  // 验证表单
  const unreviewedItems = []
  for (const [itemId, review] of Object.entries(reviewForm.value)) {
    if (!review.submitted) {
      unreviewedItems.push(review)
    }
  }

  if (unreviewedItems.length === 0) {
    ElMessage.warning('请至少评价一个商品')
    return
  }

  // 验证每个未提交的评价
  for (const review of unreviewedItems) {
    if (!review.content || review.content.trim().length < 5) {
      ElMessage.warning(`商品"${review.productName}"的评论内容不能少于5个字符`)
      return
    }
    if (!review.rating || review.rating < 1 || review.rating > 5) {
      ElMessage.warning(`商品"${review.productName}"请选择评分`)
      return
    }
  }

  reviewSubmitting.value = true
  let successCount = 0
  let failCount = 0

  try {
    // 逐个提交评价
    for (const review of unreviewedItems) {
      try {
        await createComment({
          orderId: review.orderId,
          productId: review.productId,
          content: review.content.trim(),
          rating: review.rating
        })
        review.submitted = true
        successCount++
      } catch (err) {
        console.error(`评价商品"${review.productName}"失败:`, err)
        failCount++
        // 继续提交其他评价
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功评价${successCount}个商品`)
    }
    if (failCount > 0) {
      ElMessage.warning(`${failCount}个商品评价失败`)
    }

    // 如果全部评价成功，关闭弹窗
    if (failCount === 0) {
      reviewDialogVisible.value = false
    }
  } catch (err) {
    console.error('提交评价失败:', err)
    ElMessage.error('提交评价失败: ' + (err.response?.data?.message || err.message))
  } finally {
    reviewSubmitting.value = false
  }
}

// 取消评价
const cancelReview = () => {
  reviewDialogVisible.value = false
  reviewOrder.value = null
  reviewForm.value = {}
}

// 再次购买
const handleBuyAgain = (order) => {
  ElMessage.success('已将商品加入购物车')
  // TODO: 将订单商品加入购物车
}

// 提醒发货
const handleRemind = (order) => {
  ElMessage.success('已提醒商家发货')
  // TODO: 调用提醒发货接口
}

// 删除订单
const handleDelete = (order) => {
  ElMessageBox.confirm(
    '确定要删除该订单吗？删除后无法恢复',
    '删除订单',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () => {
    try {
      await deleteOrderApi(order.id)
      // 从列表中移除
      const index = orders.value.findIndex(o => o.id === order.id)
      if (index > -1) {
        orders.value.splice(index, 1)
      }
      ElMessage.success('订单已删除')
    } catch (err) {
      console.error('删除失败:', err)
      ElMessage.error('删除失败: ' + (err.response?.data?.message || err.message))
    }
  }).catch(() => {
    // 取消删除
  })
}

// 分页切换
const handlePageChange = (page) => {
  console.log('切换到第', page, '页')
  // TODO: 加载对应页数据
}

// 菜单选择
const handleMenuSelect = (key) => {
  if (key === 'home') {
    router.push('/')
  } else if (key === 'cart') {
    router.push('/cart')
  } else if (key === 'orders') {
    router.push('/orders')
  } else if (key === 'profile') {
    router.push('/profile')
  } else if (key === 'category') {
    ElMessage.info('分类功能开发中...')
  }
}

// 跳转到首页
const goToHome = () => {
  router.push('/')
}

// 跳转到积分兑换页面
const goToExchange = () => {
  router.push('/points-exchange')
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// 获取兑换状态标签类型
const getExchangeStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'  // 待发货
    case 1: return 'primary'  // 已发货
    case 2: return 'success'  // 已完成
    default: return 'info'
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadOrderData()
})
</script>

<style scoped>
.orders-container {
  width: 100%;
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 顶部导航栏 */
.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
  height: 64px;
  padding: 0 50px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  max-width: 1400px;
  margin: 0 auto;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.nav-menu {
  flex: 1;
  margin: 0 50px;
  border-bottom: none;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

/* 订单内容 */
.orders-content {
  max-width: 1400px;
  margin: 20px auto;
  padding: 0 20px;
}

.orders-header {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 20px;
}

.orders-header h2 {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

/* 订单标签 */
.order-tabs {
  background: #fff;
  padding: 20px 20px 0;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* 订单列表 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}

/* 订单头部 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.order-info {
  display: flex;
  gap: 20px;
  align-items: center;
}

.order-no {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.order-time {
  font-size: 13px;
  color: #909399;
}

/* 订单商品列表 */
.order-items {
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
}

.order-item {
  display: flex;
  gap: 15px;
  padding: 10px 0;
}

.order-item:not(:last-child) {
  border-bottom: 1px dashed #ebeef5;
  padding-bottom: 20px;
  margin-bottom: 10px;
}

.item-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.image-error {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #c0c4cc;
  font-size: 24px;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.item-info h4 {
  font-size: 15px;
  color: #303133;
  margin: 0 0 5px 0;
  font-weight: 500;
}

.item-spec {
  font-size: 13px;
  color: #909399;
  margin: 0 0 10px 0;
}

.item-price-quantity {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-price-quantity .price {
  font-size: 16px;
  color: #303133;
  font-weight: 500;
}

.item-price-quantity .quantity {
  font-size: 14px;
  color: #909399;
}

/* 订单金额 */
.order-amount {
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fafafa;
}

.amount-detail {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #606266;
}

.total-amount {
  font-size: 16px;
}

.total-amount .label {
  color: #303133;
}

.total-amount .amount {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
  margin-left: 5px;
}

/* 订单操作 */
.order-actions {
  padding: 15px 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  flex-wrap: wrap;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

/* 移动端底部导航栏 - 默认隐藏 */
.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 56px;
  background: #fff;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  justify-content: space-around;
  align-items: center;
}

.mobile-nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  padding: 6px 16px;
  color: #909399;
  cursor: pointer;
  transition: all 0.3s;
}

.mobile-nav-item span {
  font-size: 11px;
}

.mobile-nav-item.active {
  color: #ff6a00;
}

.mobile-nav-item:active {
  transform: scale(0.95);
}

/* 响应式布局 */
@media (max-width: 768px) {
  .header {
    padding: 0 20px;
  }
  
  .nav-menu {
    display: none;
  }

  .mobile-nav {
    display: flex;
  }

  .orders-content {
    padding-bottom: 70px;
  }
  
  .order-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .order-info {
    flex-direction: column;
    gap: 5px;
    align-items: flex-start;
  }
  
  .order-amount {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .order-actions {
    justify-content: flex-start;
    flex-wrap: wrap;
  }
}

/* 订单详情对话框 */
.order-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: 25px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.detail-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 15px 0;
  padding-left: 10px;
  border-left: 3px solid #409eff;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.info-item {
  display: flex;
  align-items: flex-start;
}

.info-item.full-width {
  grid-column: span 2;
}

.info-item .label {
  color: #909399;
  min-width: 80px;
  flex-shrink: 0;
}

.info-item .value {
  color: #303133;
  word-break: break-all;
}

/* 详情商品列表 */
.detail-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-item {
  display: grid;
  grid-template-columns: 60px 1fr 80px 60px 80px;
  align-items: center;
  gap: 15px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.detail-item-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  overflow: hidden;
}

.detail-item-info h5 {
  font-size: 14px;
  color: #303133;
  margin: 0 0 5px 0;
  font-weight: 500;
}

.detail-item-info .spec {
  font-size: 12px;
  color: #909399;
  margin: 0;
}

.detail-item-price {
  font-size: 14px;
  color: #606266;
  text-align: right;
}

.detail-item-quantity {
  font-size: 14px;
  color: #909399;
  text-align: center;
}

.detail-item-total {
  font-size: 14px;
  color: #f56c6c;
  font-weight: 500;
  text-align: right;
}

/* 金额信息 */
.amount-section {
  background: #fafafa;
  padding: 15px 20px;
  border-radius: 8px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

.amount-row.total {
  border-top: 1px dashed #dcdfe6;
  margin-top: 10px;
  padding-top: 15px;
  font-size: 16px;
}

.amount-row.total .total-price {
  color: #f56c6c;
  font-size: 22px;
  font-weight: bold;
}

/* 兑换记录样式 */
.points-value {
  color: #ff6a00;
  font-weight: 600;
}

.order-shipping {
  padding: 15px 20px;
  background-color: #f8f9fa;
  border-top: 1px solid #ebeef5;
}

.shipping-info {
  display: flex;
  gap: 20px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.shipping-address {
  font-size: 14px;
  color: #606266;
}

/* 评价弹窗样式 */
.review-dialog-content {
  max-height: 60vh;
  overflow-y: auto;
}

.review-order-info {
  padding: 10px 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
  color: #606266;
}

.review-items-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item-card {
  padding: 15px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.review-product-info {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #dcdfe6;
}

.review-product-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  flex-shrink: 0;
}

.review-product-name {
  flex: 1;
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.review-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.review-rating {
  display: flex;
  align-items: center;
  gap: 10px;
}

.rating-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  min-width: 50px;
}

.review-content {
  width: 100%;
}

.review-submitted {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 15px;
  background: #f0f9ff;
  border-radius: 6px;
  border-left: 3px solid #67c23a;
}

.submitted-rating {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  color: #606266;
}

.submitted-content {
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  padding: 10px;
  background: #fff;
  border-radius: 4px;
}

.review-dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 响应式布局 */
@media (max-width: 768px) {
  .review-dialog-content {
    max-height: 50vh;
  }

  .review-product-info {
    flex-wrap: wrap;
  }

  .review-product-image {
    width: 50px;
    height: 50px;
  }

  .review-product-name {
    font-size: 14px;
    flex-basis: 100%;
  }
}
</style>
