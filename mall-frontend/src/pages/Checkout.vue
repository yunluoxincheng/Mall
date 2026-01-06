<template>
  <div class="checkout-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-content">
        <div class="logo" @click="goToHome">
          <el-icon :size="28"><ShoppingBag /></el-icon>
          <span>电子商城</span>
        </div>
        <div class="checkout-steps">
          <el-steps :active="1" finish-status="success" simple>
            <el-step title="购物车" />
            <el-step title="确认订单" />
            <el-step title="支付完成" />
          </el-steps>
        </div>
      </div>
    </div>

    <!-- 结算内容 -->
    <div class="checkout-content">
      <!-- 收货地址 -->
      <div class="section address-section">
        <h3 class="section-title">收货地址</h3>
        <el-form :model="addressForm" label-width="100px" class="address-form">
          <el-form-item label="收货人" required>
            <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
          </el-form-item>
          <el-form-item label="联系电话" required>
            <el-input v-model="addressForm.receiverPhone" placeholder="请输入收货人电话" />
          </el-form-item>
          <el-form-item label="收货地址" required>
            <el-input
              v-model="addressForm.receiverAddress"
              type="textarea"
              :rows="3"
              placeholder="请输入详细地址"
            />
          </el-form-item>
          <el-form-item label="订单备注">
            <el-input
              v-model="addressForm.remark"
              type="textarea"
              :rows="2"
              placeholder="选填，请输入订单备注"
            />
          </el-form-item>
        </el-form>
      </div>

      <!-- 优惠券选择 -->
      <div class="section coupon-section">
        <h3 class="section-title">选择优惠券</h3>
        <div class="coupon-selection">
          <!-- 不使用优惠券选项 -->
          <div
            class="coupon-option no-coupon"
            :class="{ selected: !selectedCoupon }"
            @click="selectCoupon(null)"
          >
            <el-radio v-model="useCoupon" :label="false">不使用优惠券</el-radio>
          </div>

          <!-- 加载状态 -->
          <div v-if="loadingCoupons" class="coupon-loading">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>加载优惠券中...</span>
          </div>

          <!-- 优惠券列表 -->
          <div v-else-if="availableCoupons.length > 0" class="coupon-list">
            <div
              v-for="coupon in availableCoupons"
              :key="coupon.id"
              class="coupon-card"
              :class="{
                selected: selectedCoupon && selectedCoupon.id === coupon.id,
                disabled: !coupon.available
              }"
              @click="coupon.available ? selectCoupon(coupon) : null"
            >
              <div class="coupon-left">
                <div class="coupon-amount">
                  <span v-if="coupon.type === 2">{{ coupon.discountPercentage }}折</span>
                  <span v-else>¥{{ coupon.discountAmount }}</span>
                </div>
                <div class="coupon-condition" v-if="coupon.minAmount > 0">
                  满¥{{ coupon.minAmount }}可用
                </div>
                <div class="coupon-condition" v-else>
                  无门槛
                </div>
              </div>
              <div class="coupon-right">
                <div class="coupon-name">{{ coupon.couponName }}</div>
                <div class="coupon-type">{{ coupon.typeDesc }}</div>
                <div class="coupon-validity">
                  {{ formatDate(coupon.startTime) }} 至 {{ formatDate(coupon.endTime) }}
                </div>
                <div v-if="!coupon.available" class="coupon-reason">
                  {{ coupon.unavailableReason }}
                </div>
                <div v-if="coupon.expiringSoon" class="coupon-expiring">
                  即将过期
                </div>
              </div>
              <el-radio
                v-model="selectedCouponId"
                :value="coupon.id"
                class="coupon-radio"
                :disabled="!coupon.available"
              />
            </div>
          </div>

          <!-- 无可用优惠券 -->
          <div v-else class="no-coupons">
            <p>暂无可用优惠券</p>
            <el-button type="text" @click="goToCouponCenter">前往优惠券中心领取</el-button>
          </div>
        </div>
      </div>

      <!-- 商品清单 -->
      <div class="section goods-section">
        <h3 class="section-title">商品清单</h3>
        <div class="goods-list">
          <div v-for="item in orderItems" :key="item.id" class="goods-item">
            <el-image
              :src="item.image"
              fit="cover"
              class="goods-image"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><PictureFilled /></el-icon>
                </div>
              </template>
            </el-image>
            <div class="goods-info">
              <h4>{{ item.name }}</h4>
              <p class="goods-price">¥{{ item.price }}</p>
            </div>
            <div class="goods-quantity">x{{ item.quantity }}</div>
            <div class="goods-total">¥{{ (item.price * item.quantity).toFixed(2) }}</div>
          </div>
        </div>
      </div>

      <!-- 订单金额 -->
      <div class="section summary-section">
        <div class="summary-item">
          <span class="label">商品总额：</span>
          <span class="value">¥{{ totalAmount }}</span>
        </div>
        <div class="summary-item" v-if="couponDiscount > 0">
          <span class="label discount">优惠券优惠：</span>
          <span class="value discount">-¥{{ couponDiscount }}</span>
        </div>
        <div class="summary-item total">
          <span class="label">应付金额：</span>
          <span class="value">¥{{ finalAmount }}</span>
        </div>
      </div>

      <!-- 提交按钮 -->
      <div class="submit-section">
        <el-button @click="goBack">返回购物车</el-button>
        <el-button
          type="primary"
          size="large"
          :loading="loading"
          @click="submitOrder"
        >
          提交订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingBag, PictureFilled, Loading } from '@element-plus/icons-vue'
import { createOrder, getAvailableCoupons, calculateCouponDiscount, getMemberDiscount } from '@/api/manager'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const loadingCoupons = ref(false)

// 收货地址表单
const addressForm = ref({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  remark: ''
})

// 订单商品列表
const orderItems = ref([])

// 商品总额
const totalAmount = computed(() => {
  const total = orderItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
  return total.toFixed(2)
})

// 会员折扣
const memberDiscount = ref(0)
const memberDiscountAmount = computed(() => {
  if (memberDiscount.value > 0 && memberDiscount.value < 100) {
    const total = parseFloat(totalAmount.value)
    return (total * (100 - memberDiscount.value) / 100).toFixed(2)
  }
  return '0.00'
})

// 会员折扣后金额
const amountAfterMemberDiscount = computed(() => {
  const total = parseFloat(totalAmount.value)
  const discount = parseFloat(memberDiscountAmount.value)
  return (total - discount).toFixed(2)
})

// 优惠券相关
const availableCoupons = ref([])
const selectedCoupon = ref(null)
const selectedCouponId = ref(null)
const useCoupon = ref(false)
const couponDiscount = ref('0.00')

// 最终应付金额
const finalAmount = computed(() => {
  const amount = parseFloat(amountAfterMemberDiscount.value)
  const discount = parseFloat(couponDiscount.value)
  const final = Math.max(0, amount - discount).toFixed(2)
  return final
})

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}.${date.getDate()}`
}

// 选择优惠券
const selectCoupon = async (coupon) => {
  if (!coupon) {
    selectedCoupon.value = null
    selectedCouponId.value = null
    useCoupon.value = false
    couponDiscount.value = '0.00'
    return
  }

  if (!coupon.available) {
    return
  }

  selectedCoupon.value = coupon
  selectedCouponId.value = coupon.id
  useCoupon.value = true

  // 计算优惠金额
  try {
    const response = await calculateCouponDiscount(coupon.id, parseFloat(amountAfterMemberDiscount.value))
    if (response.data && response.data.success && response.data.data.available) {
      couponDiscount.value = response.data.data.discountAmount.toFixed(2)
    } else {
      couponDiscount.value = '0.00'
    }
  } catch (err) {
    console.error('计算优惠券优惠失败:', err)
    couponDiscount.value = '0.00'
  }
}

// 加载可用优惠券
const loadAvailableCoupons = async () => {
  loadingCoupons.value = true
  try {
    const amount = parseFloat(amountAfterMemberDiscount.value)
    const response = await getAvailableCoupons(amount)

    if (response.data && response.data.success) {
      const coupons = response.data.data || []
      // 为每个优惠券添加可用性判断
      availableCoupons.value = coupons.map(coupon => {
        const available = true
        let unavailableReason = ''

        // 检查使用门槛
        if (coupon.minAmount && amount < coupon.minAmount) {
          unavailableReason = `订单金额不满${coupon.minAmount}元`
        }

        return {
          ...coupon,
          available,
          unavailableReason
        }
      })
    }
  } catch (err) {
    console.error('加载优惠券失败:', err)
    availableCoupons.value = []
  } finally {
    loadingCoupons.value = false
  }
}

// 跳转到优惠券中心
const goToCouponCenter = () => {
  router.push('/coupon-center')
}

// 加载会员折扣
const loadMemberDiscount = async () => {
  try {
    const response = await getMemberDiscount()
    if (response.data && response.data.success && response.data.data) {
      memberDiscount.value = response.data.data.discount || 0
    }
  } catch (err) {
    console.error('获取会员折扣失败:', err)
  }
}

// 监听商品列表变化，重新加载优惠券
watch(orderItems, () => {
  if (orderItems.value.length > 0) {
    loadMemberDiscount()
    loadAvailableCoupons()
  }
}, { deep: true })

// Get product data from sessionStorage (from cart or buyNow)
onMounted(() => {
  // Check if there's a buyNowOrder (direct purchase)
  const buyNowData = sessionStorage.getItem('buyNowOrder')
  const cartData = sessionStorage.getItem('checkoutItems')

  if (buyNowData) {
    try {
      const orderData = JSON.parse(buyNowData)
      // Convert buyNow order format to checkout items format
      orderItems.value = [
        {
          productId: orderData.productId,
          name: orderData.productName,
          price: orderData.price,
          quantity: orderData.quantity,
          image: '', // Will be filled from product API if needed
          spec: orderData.spec
        }
      ]
      console.log('Direct purchase product:', orderItems.value)
      // Clear buyNowOrder after loading
      sessionStorage.removeItem('buyNowOrder')
    } catch (err) {
      console.error('Parse buyNow order failed:', err)
      ElMessage.warning('无效的商品数据')
      router.push('/cart')
    }
  } else if (cartData) {
    // Load from cart checkout
    orderItems.value = JSON.parse(cartData)
    console.log('Checkout items:', orderItems.value)
  } else {
    ElMessage.warning('没有商品可以结算')
    router.push('/cart')
  }
})

// 提交订单
const submitOrder = async () => {
  // 验证表单
  if (!addressForm.value.receiverName) {
    ElMessage.warning('请填写收货人姓名')
    return
  }
  if (!addressForm.value.receiverPhone) {
    ElMessage.warning('请填写收货人电话')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(addressForm.value.receiverPhone)) {
    ElMessage.warning('请填写正确的手机号码')
    return
  }
  if (!addressForm.value.receiverAddress) {
    ElMessage.warning('请填写收货地址')
    return
  }

  loading.value = true
  try {
    // Check if this is a direct purchase (buyNow) or cart checkout
    // Direct purchase: orderItems has 'productId' property instead of 'id'
    const isBuyNow = orderItems.value.length > 0 && orderItems.value[0].productId !== undefined

    let orderData
    if (isBuyNow) {
      // Direct purchase - create order from product detail
      orderData = {
        products: orderItems.value.map(item => ({
          productId: parseInt(item.productId),
          quantity: parseInt(item.quantity),
          spec: item.spec || ''
        })),
        receiverName: addressForm.value.receiverName.trim(),
        receiverPhone: addressForm.value.receiverPhone.trim(),
        receiverAddress: addressForm.value.receiverAddress.trim(),
        remark: addressForm.value.remark ? addressForm.value.remark.trim() : ''
      }
    } else {
      // Cart checkout - use cartIds
      const cartIds = orderItems.value.map(item => item.id).filter(id => id > 0)
      if (cartIds.length === 0) {
        ElMessage.error('没有有效的购物车商品')
        return
      }
      orderData = {
        cartIds: cartIds,
        receiverName: addressForm.value.receiverName.trim(),
        receiverPhone: addressForm.value.receiverPhone.trim(),
        receiverAddress: addressForm.value.receiverAddress.trim(),
        remark: addressForm.value.remark
      }
    }

    // 添加优惠券ID（如果选择了）
    if (selectedCoupon.value) {
      orderData.userCouponId = selectedCoupon.value.id
    }

    console.log('Create order data:', orderData)
    const response = await createOrder(orderData)

    if (response.data && response.data.success) {
      ElMessage.success('订单创建成功！')
      // Clear sessionStorage
      sessionStorage.removeItem('checkoutItems')
      sessionStorage.removeItem('buyNowOrder')
      // Navigate to orders page
      router.push('/orders')
    } else {
      ElMessage.error('创建订单失败')
    }
  } catch (err) {
    console.error('Failed to create order:', err)
    console.error('Error response data:', err.response?.data)
    console.error('Error response status:', err.response?.status)
    console.error('Error response headers:', err.response?.headers)

    // 处理优惠券失效错误
    if (err.response?.data?.code === 'COUPON_ALREADY_USED' ||
        err.response?.data?.code === 'COUPON_EXPIRED') {
      ElMessage.error('优惠券已失效，请重新选择')
      loadAvailableCoupons()
      selectCoupon(null)
      return
    }

    const errorMsg = err.response?.data?.errors ?
      JSON.stringify(err.response.data.errors) :
      (err.response?.data?.message || err.message)
    ElMessage.error('创建订单失败：' + errorMsg)
  } finally {
    loading.value = false
  }
}

// 返回购物车
const goBack = () => {
  router.push('/cart')
}

// 跳转到首页
const goToHome = () => {
  router.push('/')
}
</script>

<style scoped>
.checkout-container {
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
  padding: 0 50px;
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 80px;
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

.checkout-steps {
  flex: 1;
  max-width: 600px;
  margin: 0 100px;
}

/* 结算内容 */
.checkout-content {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.section {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin: 0 0 20px 0;
  padding-bottom: 15px;
  border-bottom: 2px solid #f5f7fa;
}

/* 收货地址 */
.address-form {
  max-width: 600px;
}

/* 优惠券选择 */
.coupon-selection {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.coupon-option {
  padding: 15px 20px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.coupon-option:hover {
  border-color: #409eff;
}

.coupon-option.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.coupon-loading {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 30px;
  color: #909399;
  font-size: 14px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-card {
  display: grid;
  grid-template-columns: 100px 1fr 30px;
  gap: 15px;
  padding: 15px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  background: #fff;
}

.coupon-card:hover:not(.disabled) {
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.coupon-card.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.coupon-card.disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background-color: #f5f7fa;
}

.coupon-left {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 6px;
  color: #fff;
}

.coupon-amount {
  font-size: 24px;
  font-weight: bold;
}

.coupon-condition {
  font-size: 12px;
  margin-top: 5px;
  opacity: 0.9;
}

.coupon-right {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.coupon-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.coupon-type {
  font-size: 13px;
  color: #909399;
}

.coupon-validity {
  font-size: 12px;
  color: #c0c4cc;
}

.coupon-reason {
  font-size: 12px;
  color: #f56c6c;
  margin-top: 5px;
}

.coupon-expiring {
  position: absolute;
  top: 10px;
  right: 50px;
  padding: 2px 8px;
  background-color: #f56c6c;
  color: #fff;
  font-size: 11px;
  border-radius: 10px;
}

.coupon-radio {
  display: flex;
  align-items: flex-start;
  padding-top: 5px;
}

.no-coupons {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.no-coupons p {
  margin: 0 0 15px 0;
  font-size: 14px;
}

/* 商品清单 */
.goods-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.goods-item {
  display: grid;
  grid-template-columns: 80px 1fr 100px 120px;
  align-items: center;
  gap: 20px;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.goods-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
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

.goods-info h4 {
  font-size: 16px;
  color: #303133;
  margin: 0 0 8px 0;
  font-weight: 500;
}

.goods-price {
  font-size: 14px;
  color: #ff6b6b;
  margin: 0;
}

.goods-quantity {
  text-align: center;
  color: #606266;
  font-size: 14px;
}

.goods-total {
  text-align: right;
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
}

/* 订单金额 */
.summary-section {
  background: #f8f9fa;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  font-size: 16px;
}

.summary-item.total {
  border-top: 2px solid #e4e7ed;
  padding-top: 20px;
  margin-top: 10px;
}

.summary-item.total .label {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.summary-item.total .value {
  font-size: 24px;
  font-weight: bold;
  color: #ff6b6b;
}

.summary-item .label.discount,
.summary-item .value.discount {
  color: #67c23a;
}

/* 提交按钮 */
.submit-section {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  padding: 30px 0;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .checkout-container {
    padding: 10px;
  }

  .header {
    padding: 0 15px;
  }

  .checkout-steps {
    display: none;
  }

  .checkout-content {
    padding: 10px;
  }

  .section {
    padding: 15px;
    margin-bottom: 15px;
  }

  .coupon-card {
    grid-template-columns: 80px 1fr;
    gap: 10px;
  }

  .coupon-radio {
    display: none;
  }

  .goods-item {
    grid-template-columns: 60px 1fr;
    gap: 10px;
  }

  .goods-quantity,
  .goods-total {
    display: none;
  }

  .goods-image {
    width: 60px;
    height: 60px;
  }

  .submit-section {
    flex-direction: column;
    gap: 10px;
  }

  .submit-section .el-button {
    width: 100%;
  }

  .address-form {
    max-width: 100%;
  }

  .address-form :deep(.el-form-item__label) {
    width: 80px !important;
  }
}
</style>
