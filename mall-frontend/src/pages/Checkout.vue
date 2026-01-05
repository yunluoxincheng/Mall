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
        <div class="summary-item total">
          <span class="label">应付金额：</span>
          <span class="value">¥{{ totalAmount }}</span>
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
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ShoppingBag, PictureFilled } from '@element-plus/icons-vue'
import { createOrder } from '@/api/manager'

const router = useRouter()
const route = useRoute()
const loading = ref(false)

// 收货地址表单
const addressForm = ref({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  remark: ''
})

// 订单商品列表
const orderItems = ref([])

// 总金额
const totalAmount = computed(() => {
  const total = orderItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
  return total.toFixed(2)
})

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
      ElMessage.warning('Invalid product data')
      router.push('/cart')
    }
  } else if (cartData) {
    // Load from cart checkout
    orderItems.value = JSON.parse(cartData)
    console.log('Checkout items:', orderItems.value)
  } else {
    ElMessage.warning('No products to checkout')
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

// ... existing code ...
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
        ElMessage.error('No valid cart items to checkout')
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
    
    console.log('Create order data:', orderData)
    const response = await createOrder(orderData)
    
    if (response.data && response.data.success) {
      ElMessage.success('Order created successfully!')
      // Clear sessionStorage
      sessionStorage.removeItem('checkoutItems')
      sessionStorage.removeItem('buyNowOrder')
      // Navigate to orders page
      router.push('/orders')
    } else {
      ElMessage.error('Failed to create order')
    }
  } catch (err) {
    console.error('Failed to create order:', err)
    console.error('Error response data:', err.response?.data)
    console.error('Error response status:', err.response?.status)
    console.error('Error response headers:', err.response?.headers)
    const errorMsg = err.response?.data?.errors ? 
      JSON.stringify(err.response.data.errors) : 
      (err.response?.data?.message || err.message)
    ElMessage.error('Failed to create order: ' + errorMsg)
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
