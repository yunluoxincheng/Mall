<template>
    <div class="home-container">
      <!-- 顶部背景区域 -->
      <div class="header-background">
        <!-- 用户信息区域 - 下拉菜单 -->
        <el-dropdown trigger="click" @command="handleUserCommand">
          <div class="user-info-section">
            <el-avatar :size="50" :src="userInfo.avatar || undefined" class="user-avatar-small">
              <el-icon :size="24"><UserFilled /></el-icon>
            </el-avatar>
            <div class="user-info-text">
              <div class="user-nickname">{{ userInfo.nickname || '请登录' }}</div>
            </div>
            <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="!userInfo.userId" command="login">
                <el-icon><User /></el-icon>
                登录/注册
              </el-dropdown-item>
              <template v-else>
                <el-dropdown-item command="profile">
                  <el-icon><UserFilled /></el-icon>
                  个人空间
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided class="logout-item">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </template>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      
      <!-- 毛玻璃导航栏 -->
      <div class="header">
        <div class="header-content">
          <div class="logo">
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
          <div class="header-actions">
            <el-input
              v-model="searchText"
              placeholder="搜索商品、品牌、款式..."
              class="search-input"
              :prefix-icon="Search"
              @keyup.enter="performSearch"
            />
          </div>
        </div>
      </div>

      <!-- 轮播图和分类栏 -->
      <div class="carousel-section">
        <!-- 左侧分类导航 - 使用悬停式分类组件 -->
        <div class="category-nav">
          <CategoryHoverNav
            v-model="selectedCategoryId"
            mode="navigation"
            @select="handleCategorySelect"
          />
        </div>
        <!-- 轮播图和会员中心卡片 -->
        <div class="carousel-content">
          <!-- 轮播图 - 支持图片和视频 -->
          <div class="carousel-container">
            <el-carousel 
              height="400px" 
              :interval="carouselInterval" 
              :autoplay="shouldAutoplay"
              :arrow="'never'"
              :indicator-position="'none'"
              ref="carouselRef"
              @change="handleCarouselChange"
              :transition-item-class="'no-transition'"
            >
              <el-carousel-item v-for="(banner, index) in banners" :key="index">
                <div class="carousel-item" :class="{ 'video-item': banner.type === 'video' }" :style="{ backgroundColor: banner.color }">
                  <!-- 如果是视频，显示视频（桌面端） -->
                  <video v-if="banner.type === 'video' && !isMobile"
                    class="banner-video"
                    :src="banner.video"
                    autoplay
                    muted
                    :key="`video-${index}-${currentCarouselIndex}`"
                    @ended="handleVideoEnded"
                  />
                  <!-- 手机端显示占位符 -->
                  <div v-if="banner.type === 'video' && isMobile" class="video-placeholder">
                    <p>{{ banner.title }}</p>
                  </div>
                  <!-- 如果有自定义图片，显示图片 -->
                  <img v-else-if="banner.image" :src="banner.image" class="banner-image" alt="banner" />
                  <!-- 没有图片或视频时显示文字 -->
                  <template v-else>
                    <h2>{{ banner.title }}</h2>
                    <p>{{ banner.subtitle }}</p>
                  </template>
                </div>
              </el-carousel-item>
            </el-carousel>
          </div>
          <!-- 会员中心半部分盒子 -->
          <div class="vip-card-wrapper">
            <!-- 会员中心上半部分 -->
            <div class="vip-card-top">
              <VipCenter ref="vipCenterRef" />
            </div>
            <!-- 活动盒子 -->
            <div class="activity-carousel">
              <el-carousel 
                height="180px" 
                :interval="4000" 
                :autoplay="true"
              >
                <el-carousel-item v-for="(activity, idx) in activities" :key="idx">
                  <div class="activity-item" :style="{ backgroundColor: activity.color }" @click="handleActivityClick(activity)" style="cursor: pointer;">
                    <div class="activity-content">
                      <div class="activity-title">{{ activity.title }}</div>
                      <div class="activity-desc">{{ activity.desc }}</div>
                    </div>
                  </div>
                </el-carousel-item>
              </el-carousel>
            </div>
          </div>
        </div>
      </div>

      <!-- 商品展示区 -->
      <div class="products-section">
        <div class="section-title">
          <div class="title-header">
            <h2>{{ selectedCategoryId ? '分类商品' : '热门商品' }}</h2>
            <span
              v-if="selectedCategoryId"
              class="clear-filter-btn"
              @click="clearCategoryFilter"
            >
              显示全部
            </span>
          </div>
          <el-divider />
        </div>
        
        <div class="products-grid">
          <el-card 
            v-for="product in products" 
            :key="product.id" 
            class="product-card"
            shadow="hover"
            @click="goToProductDetail(product.id)"
          >
            <template #header>
              <div class="product-image">
                <el-image 
                  :src="product.image" 
                  fit="cover"
                  :lazy="true"
                >
                  <template #placeholder>
                    <div class="image-placeholder">
                      <el-icon :size="50"><Picture /></el-icon>
                    </div>
                  </template>
                  <template #error>
                    <div class="image-error">
                      <el-icon :size="50"><PictureFilled /></el-icon>
                    </div>
                  </template>
                </el-image>
              </div>
            </template>
            
            <div class="product-info">
              <h3 class="product-name" :title="product.name">{{ product.name }}</h3>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
              </div>
              <div class="product-meta">
                <span><el-icon><Star /></el-icon> {{ product.rating }}</span>
                <span>销量: {{ product.sales }}</span>
              </div>
            </div>
            
            <template #footer>
              <el-button 
                type="primary" 
                size="small" 
                style="width: 100%"
                @click.stop="handleAddToCart(product)"
              >
                <el-icon><ShoppingCart /></el-icon>
                加入购物车
              </el-button>
            </template>
          </el-card>
        </div>

        <!-- 分页组件 -->
        <div class="pagination-wrapper" v-if="total > 0">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next, jumper"
            :background="true"
            @current-change="handlePageChange"
          />
        </div>
      </div>

      <!-- 移动端底部导航栏 -->
      <div class="mobile-nav">
        <div class="mobile-nav-item" :class="{ active: activeMenu === 'home' }" @click="handleMenuSelect('home')">
          <el-icon :size="22"><HomeFilled /></el-icon>
          <span>首页</span>
        </div>
        <div class="mobile-nav-item" :class="{ active: activeMenu === 'cart' }" @click="handleMenuSelect('cart')">
          <el-icon :size="22"><ShoppingCartFull /></el-icon>
          <span>购物车</span>
        </div>
        <div class="mobile-nav-item" :class="{ active: activeMenu === 'orders' }" @click="handleMenuSelect('orders')">
          <el-icon :size="22"><List /></el-icon>
          <span>订单</span>
        </div>
        <div class="mobile-nav-item" :class="{ active: activeMenu === 'profile' }" @click="handleMenuSelect('profile')">
          <el-icon :size="22"><UserFilled /></el-icon>
          <span>我的</span>
        </div>
      </div>
    </div>
</template>

<script setup>
    import { ref, onMounted, watch, onBeforeUnmount } from 'vue'
    import { useRouter, useRoute } from 'vue-router'
    import { ElMessage, ElMessageBox } from 'element-plus'
    import axios from '@/axios'
    import Cookies from 'js-cookie'
    import { addToCart, getUserInfo } from '@/api/manager'
    import { 
      ShoppingBag, 
      Search, 
      User,
      UserFilled,
      Medal,
      Picture, 
      PictureFilled,
      Star,
      ShoppingCart,
      HomeFilled,
      ShoppingCartFull,
      List,
      ArrowDown,
      SwitchButton,
      Discount,
      Present
    } from '@element-plus/icons-vue'
    import VipCenter from '@/components/VipCenter.vue'
    import CategoryHoverNav from '@/components/CategoryHoverNav.vue'

    const router = useRouter()
    const route = useRoute()
    const vipCenterRef = ref(null)
    const searchText = ref('')
    const activeMenu = ref('home')
    const loading = ref(false)
    const currentCarouselIndex = ref(0)
    const carouselRef = ref(null)
    const carouselInterval = ref(99999999) // 设置很大的时间，有效禁止自动切换
    const shouldAutoplay = ref(false) // 不自动潤播，由视频结束事件控制
    const isMobile = ref(false) // 是否为手机端

    // 用户信息
    const userInfo = ref({
      userId: null,
      nickname: '',
      avatar: '',
      vipStatus: false,
      vipLevel: ''
    })

    // 轮播图数据 - 支持图片和视频
    const banners = ref([
      {
        type: 'video',
        title: '',
        subtitle: '',
        color: '#000',
        video: '/videos/promo-video-1.mp4' // 使用公共路径
      },
      {
        type: 'video',
        title: '',
        subtitle: '',
        color: '#000',
        video: '/videos/promo-video-2.mp4' // 使用公共路径
      },
      {
        type: 'video',
        title: '',
        subtitle: '',
        color: '#000',
        video: '/videos/promo-video-3.mp4' // 使用公共路径
      },
      {
        type: 'video',
        title: '',
        subtitle: '',
        color: '#000',
        video: '/videos/promo-video-4.mp4' // 使用公共路径
      },
    ])

    // 活动信息轮播数据
    const activities = ref([
      {
        title: '优惠券领取',
        desc: '点击领取优惠券',
        color: '#ff6a00',
        type: 'coupon'
      },
      {
        title: '积分不会帲',
        desc: '不断筍积，升级会员',
        color: '#409eff',
        type: 'points'
      },
      {
        title: '会员专享',
        desc: '更优惠的会员专居',
        color: '#67c23a',
        type: 'vip'
      }
    ])
    const products = ref([])

    // 当前选中的分类ID
    const selectedCategoryId = ref(null)

    // 分页相关状态
    const currentPage = ref(1)
    const pageSize = ref(40) // 每页默认展示40条
    const total = ref(0)

    // 分类选择处理 - 在主页筛选商品
    const handleCategorySelect = (category) => {
      selectedCategoryId.value = category.id
      currentPage.value = 1 // 切换分类时重置页码
      loadProducts()
      ElMessage.success(`已筛选分类：${category.name}`)
    }

    // 清除分类筛选
    const clearCategoryFilter = () => {
      selectedCategoryId.value = null
      currentPage.value = 1 // 清除筛选时重置页码
      loadProducts()
      ElMessage.info('已显示全部商品')
    }

    // 页码变化处理
    const handlePageChange = (page) => {
      currentPage.value = page
      loadProducts()
      // 滚动到商品区域顶部
      document.querySelector('.products-section')?.scrollIntoView({ behavior: 'smooth' })
    }

    // 轮播图切换处理
    const handleCarouselChange = (index) => {
      currentCarouselIndex.value = index
      console.log('轮播开始播放第', index, '项')
      // 每个页面切换时，且是图片则加1.5秒后自动切换
      const banner = banners.value[index]
      if (banner.type === 'image') {
        // 图片的情况下，1.5秒后自动切换
        setTimeout(() => {
          if (carouselRef.value) {
            carouselRef.value.next()
          }
        }, 1500)
      }
    }

    // 视频播放完成事件
    const handleVideoEnded = () => {
      console.log('视频播放完成，切换下一项')
      if (carouselRef.value) {
        carouselRef.value.next()
      }
    }

    // 获取用户信息
    const loadUserInfo = async () => {
      console.log('开始加载用户信息...')
      const adminInfo = Cookies.get('admin_info')
      const userAvatar = localStorage.getItem('user_avatar')
      console.log('从 Cookie 读取的用户信息:', adminInfo)
      console.log('从 localStorage 读取的头像长度:', userAvatar?.length)
      
      if (adminInfo) {
        try {
          // 从后端API获取最新的用户信息
          const response = await getUserInfo()
          if (response.data && response.data.success) {
            const userData = response.data.data
            userInfo.value = {
              userId: userData.id,
              nickname: userData.nickname || userData.username || '用户',
              avatar: userData.avatar || userAvatar || '',  // 从API或localStorage读取头像
              vipStatus: true, // 已登录用户视为VIP状态
              vipLevel: `VIP${userData.level || 1}`
            }
          } else {
            // API调用失败，使用cookie中的信息
            const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
            console.log('解析后的用户信息:', userInfoData)
            
            userInfo.value = {
              userId: userInfoData.userId,
              nickname: userInfoData.nickname || userInfoData.username || '用户',
              avatar: userAvatar || '',  // 从 localStorage 读取头像
              vipStatus: false,
              vipLevel: ''
            }
          }
          
          console.log('用户信息加载成功:', userInfo.value)
        } catch (err) {
          console.error('从API获取用户信息失败:', err)
          // API调用失败，使用cookie中的信息
          try {
            const userInfoData = typeof adminInfo === 'string' ? JSON.parse(adminInfo) : adminInfo
            console.log('解析后的用户信息:', userInfoData)
            
            userInfo.value = {
              userId: userInfoData.userId,
              nickname: userInfoData.nickname || userInfoData.username || '用户',
              avatar: userAvatar || '',  // 从 localStorage 读取头像
              vipStatus: false,
              vipLevel: ''
            }
          } catch (parseErr) {
            console.error('解析用户信息失败:', parseErr)
            // 设置未登录状态
            userInfo.value = {
              userId: null,
              nickname: '请登录',
              avatar: '',
              vipStatus: false,
              vipLevel: ''
            }
          }
        }
      } else {
        console.warn('Cookie中没有用户信息，显示未登录状态')
        // Cookie 中没有用户信息，显示未登录状态
        userInfo.value = {
          userId: null,
          nickname: '请登录',
          avatar: '',
          vipStatus: false,
          vipLevel: ''
        }
      }
    }

    // 处理用户下拉菜单命令
    const handleUserCommand = (command) => {
      switch (command) {
        case 'login':
          router.push('/login')
          break
        case 'profile':
          router.push('/profile')
          break
        case 'logout':
          ElMessageBox.confirm('确定要退出登录吗？', '退出确认', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }).then(() => {
            // 移除第三方AI脚本
            removeAIScript()
            
            // 清除登录信息
            Cookies.remove('admin_info')
            Cookies.remove('admin_token')
            localStorage.removeItem('user_avatar')
            
            // 重置用户信息
            userInfo.value = {
              userId: null,
              nickname: '',
              avatar: '',
              vipStatus: false,
              vipLevel: ''
            }
            
            ElMessage.success('已退出登录')
            router.push('/login')
          }).catch(() => {
            // 取消操作
          })
          break
      }
    }

    // 获取商品列表
    const loadProducts = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: currentPage.value,
          pageSize: pageSize.value
        }

        // 如果选中了分类，添加分类筛选条件
        if (selectedCategoryId.value) {
          params.categoryId = selectedCategoryId.value
        }

        const response = await axios.get('/product/page', { params })

        console.log('商品列表响应:', response)

        if (response.data && response.data.success) {
          const productData = response.data.data
          const productList = productData.records || []

          // 保存总商品数
          total.value = productData.total || 0

          products.value = productList.map(item => ({
            id: item.id,
            name: item.name,
            subtitle: item.subtitle,
            price: item.price,
            originalPrice: item.originalPrice,
            image: item.image || 'https://via.placeholder.com/300x300?text=No+Image',
            rating: 4.5, // 如果后端没有评分，使用默认值
            sales: item.sales || 0,
            stock: item.stock,
            brand: item.brand
          }))

          console.log('商品列表加载成功:', products.value.length, '个商品，总计', total.value, '件')
        } else {
          ElMessage.error('获取商品列表失败')
        }
      } catch (err) {
        console.error('获取商品列表失败:', err)
        ElMessage.error('获取商品列表失败: ' + (err.response?.data?.message || err.message))
        
        // 使用模拟数据作为后备
        products.value = [
          {
            id: 1,
            name: 'iPhone 15 Pro Max 256GB 深空黑色',
            price: 9999,
            originalPrice: 10999,
            image: 'https://via.placeholder.com/300x300?text=iPhone+15+Pro',
            rating: 4.9,
            sales: 12580
          },
          {
            id: 2,
            name: 'MacBook Pro 14英寸 M3芯片',
            price: 14999,
            originalPrice: 15999,
            image: 'https://via.placeholder.com/300x300?text=MacBook+Pro',
            rating: 4.8,
            sales: 8560
          }
        ]
      } finally {
        loading.value = false
      }
    }

    // 跳转到商品详情页
    const goToProductDetail = (productId) => {
      console.log('跳转到商品详情:', productId)
      router.push(`/product/${productId}`)
    }
    
    // 跳转到会员中心
    const goToVipCenter = () => {
      router.push('/vip-center')
    }

    // 添加到购物车
    const handleAddToCart = async (product) => {
      // 检查登录状态
      const adminInfo = Cookies.get('admin_info')
      if (!adminInfo) {
        ElMessage.warning('请先登录')
        router.push('/login')
        return
      }

      try {
        await addToCart({
          productId: product.id,
          quantity: 1
        })
        ElMessage.success('已加入购物车！')
      } catch (err) {
        console.error('加入购物车失败:', err)
        if (err.response?.status === 401) {
          ElMessage.warning('登录已过期，请重新登录')
          router.push('/login')
        } else {
          ElMessage.error('加入购物车失败: ' + (err.response?.data?.message || err.message))
        }
      }
    }



    // 处理活动点击
    const handleActivityClick = (activity) => {
      if (activity.type === 'coupon') {
        router.push('/coupon-center')
      } else if (activity.type === 'points') {
        router.push('/points-exchange')
      }
    }
    const performSearch = () => {
      if (searchText.value.trim()) {
        router.push(`/search?keyword=${encodeURIComponent(searchText.value)}`)
      } else {
        ElMessage.warning('请输入搜索关键词')
      }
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
      }
    }

    // 检测是否为手机端
    const checkMobileView = () => {
      isMobile.value = window.innerWidth <= 1024
    }

    // 加载第三方AI脚本
    const loadAIScript = () => {
      // 检查是否已经加载
      if (document.querySelector('script[src*="aipower"]')) {
        return
      }
      
      window.$$aaConfig = {
        uuid: "0cc78e74-8267-4845-b0e3-8c9430493ac5",
        url: "https://aipower.yingdao.com/agent/0cc78e74-8267-4845-b0e3-8c9430493ac5/share",
        apiUrl: "https://power-api.yingdao.com",
      }
      const script = document.createElement('script')
      script.src = "https://aipower.yingdao.com/embed.min.js"
      script.async = true
      document.body.appendChild(script)
    }

    // 移除第三方AI脚本
    const removeAIScript = () => {
      const aiScripts = document.querySelectorAll('script[src*="aipower"]')
      aiScripts.forEach(script => script.remove())
      
      const aiElements = document.querySelectorAll('[class*="aa-"], [id*="aa-"], .aa-embed-container, .aa-floating-button')
      aiElements.forEach(element => element.remove())
      
      delete window.$$aaConfig
    }

    // 组件挂载时加载数据
    onMounted(() => {
      console.log('页面加载，开始加载数据')
      checkMobileView()
      window.addEventListener('resize', checkMobileView)
      loadUserInfo()
      loadProducts()
      
      // 仅在用户已登录时加载第三方AI嵌入脚本
      const adminInfo = Cookies.get('admin_info')
      if (adminInfo) {
        loadAIScript()
      }
    })

    // 监听路由变化，当从登录页返回时重新加载用户信息
    watch(() => route.path, (newPath, oldPath) => {
      console.log(`路由变化: ${oldPath} -> ${newPath}`)
      if (oldPath === '/login' && (newPath === '/' || newPath === '/home')) {
        console.log('从登录页返回，重新加载用户信息')
        // 延迟加载，等待 Cookie 设置完成
        setTimeout(() => {
          loadUserInfo()
          // 登录成功后加载第三方AI脚本
          const adminInfo = Cookies.get('admin_info')
          if (adminInfo) {
            loadAIScript()
          }
        }, 100)
      }
      // 当从订单页返回时，刷新订单数
      if (oldPath === '/orders' && newPath === '/') {
        console.log('从订单页返回，刷新订单数')
        if (vipCenterRef.value) {
          vipCenterRef.value.refreshOrderCount()
        }
      }
    })

    // 监听 Cookie 变化（当用户登录成功时）
    watch(() => Cookies.get('admin_info'), (newValue, oldValue) => {
      console.log('Cookie 变化检测:', { oldValue, newValue })
      if (newValue && newValue !== oldValue) {
        console.log('检测到用户登录，更新用户信息')
        loadUserInfo()
      }
    }, { deep: true })

    // 组件卸载时移除事件监听
    onBeforeUnmount(() => {
      window.removeEventListener('resize', checkMobileView)
    })
</script>

<style scoped>
    .home-container {
      width: 100%;
      min-height: 100vh;
      background-color: #f5f7fa;
      overflow-y: auto;
      overflow-x: hidden;
      position: relative;
    }

    /* 顶部背景区域 */
    .header-background {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 280px;
      background-image: url('@/assets/homebg.jpg');
      background-size: cover;
      background-position: center;
      z-index: 0;
      display: flex;
      justify-content: flex-end;
      align-items: flex-start;
      padding: 20px 50px;
    }

    /* 毛玻璃导航栏 */
    .header {
      background: rgba(255, 255, 255, 0.5);
      backdrop-filter: blur(20px);
      -webkit-backdrop-filter: blur(20px);
      box-shadow: 0 2px 16px rgba(0, 0, 0, 0.08);
      border-bottom: 1px solid rgba(255, 255, 255, 0.3);
      position: sticky;
      top: 0;
      z-index: 1000;
      height: 64px;
      padding: 0 50px;
      margin-top: 216px;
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
      background: transparent !important;
    }

    .nav-menu :deep(.el-menu-item) {
      background: transparent !important;
    }

    .nav-menu :deep(.el-menu-item:hover) {
      background: rgba(64, 158, 255, 0.1) !important;
    }

    .nav-menu :deep(.el-menu-item.is-active) {
      background: rgba(64, 158, 255, 0.15) !important;
      border-bottom-color: #409eff;
    }

    .header-actions {
      display: flex;
      align-items: center;
      gap: 15px;
    }

    /* 用户信息区域 */
    .user-info-section {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 12px 20px;
      border-radius: 50px;
      background: transparent;
      cursor: pointer;
      transition: all 0.3s ease;
    }

    .user-info-section:hover {
      background: rgba(255, 255, 255, 0.2);
      transform: scale(1.05);
    }

    .user-avatar-small {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      cursor: pointer;
    }

    .user-info-text {
      display: flex;
      flex-direction: column;
      gap: 2px;
    }

    .user-nickname {
      font-size: 15px;
      font-weight: 600;
      color: #fff;
      line-height: 1.2;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
    }

    .dropdown-arrow {
      color: #fff;
      font-size: 14px;
      transition: transform 0.3s;
    }

    .user-info-section:hover .dropdown-arrow {
      transform: rotate(180deg);
    }

    .search-input {
      width: 380px;
    }

    .search-input :deep(.el-input__wrapper) {
      border-radius: 25px;
      padding: 10px 22px;
      background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.9) 100%);
      box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
      border: 1px solid rgba(255, 255, 255, 0.5);
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      backdrop-filter: blur(10px);
    }

    .search-input :deep(.el-input__wrapper:hover) {
      box-shadow: 0 12px 30px rgba(255, 106, 0, 0.15);
      transform: translateY(-2px);
      background: linear-gradient(135deg, rgba(255, 255, 255, 1) 0%, rgba(255, 255, 255, 0.95) 100%);
      border-color: rgba(255, 106, 0, 0.3);
    }

    .search-input :deep(.el-input__wrapper.is-focus) {
      box-shadow: 0 15px 40px rgba(255, 106, 0, 0.25);
      background: rgba(255, 255, 255, 1);
      border-color: rgba(255, 106, 0, 0.5);
    }

    .search-input :deep(.el-input__inner) {
      font-size: 15px;
      height: 36px;
      color: #303133;
    }

    .search-input :deep(.el-input__inner::placeholder) {
      color: #bfbfbf;
    }

    .search-input :deep(.el-input__prefix) {
      font-size: 18px;
      color: #ff6a00;
    }

    /* 轮播图和分类栏容器 */
    .carousel-section {
      max-width: 1400px;
      margin: 30px auto;
      padding: 0 20px;
      display: flex;
      gap: 20px;
      position: relative;
      z-index: 2001;
    }

    .carousel-content {
      flex: 1;
      display: flex;
      gap: 20px;
      height: 400px;
    }

    .carousel-container {
      flex: 1;
    }

    .vip-card-wrapper {
      width: 300px;
      height: 400px;
      flex-shrink: 0;
      overflow: hidden;
      display: flex;
      flex-direction: column;
      gap: 0;
    }

    .vip-card-top {
      flex: 1;
      min-height: 240px;
      overflow: auto;
    }

    .activity-carousel {
      height: 160px;
      flex-shrink: 0;
      border-radius: 0 0 8px 8px;
      overflow: hidden;
    }

    .activity-carousel :deep(.el-carousel) {
      height: 100%;
      border-radius: 8px 8px 0 0;
    }

    .activity-item {
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 20px;
      box-sizing: border-box;
    }

    .activity-content {
      color: white;
      text-align: center;
      width: 100%;
    }

    .activity-title {
      font-size: 18px;
      font-weight: bold;
      margin-bottom: 8px;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
    }

    .activity-desc {
      font-size: 12px;
      opacity: 0.9;
      text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
    }









    /* 左侧分类导航 - 调整高度以适应12个分类 */
    .category-nav {
      width: 200px;
      height: 450px; /* 从400px增加到450px，12个分类每个约37.5px，更舒适 */
      background: #fff;
      border-radius: 16px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
      overflow: visible;
      flex-shrink: 0;
      display: flex;
      flex-direction: column;
      position: relative;
      z-index: 1;
    }

    .category-item {
      flex: 1;
      display: flex;
      align-items: center;
      padding: 0 20px;
      font-size: 14px;
      color: #303133;
      cursor: pointer;
      transition: all 0.3s ease;
      border-left: 3px solid transparent;
    }

    .category-item:hover {
      background: linear-gradient(90deg, #fff5f0 0%, #fff 100%);
      color: #ff6a00;
      border-left-color: #ff6a00;
    }

    /* CategoryHoverNav 组件样式适配 */
    .category-nav :deep(.category-hover-nav) {
      width: 100%;
      height: 100%;
      display: flex;
      flex-direction: column;
    }

    /* 调整一级分类为纵向布局 */
    .category-nav :deep(.level1-categories) {
      display: flex;
      flex-direction: column;
      height: 100%;
      gap: 0;
    }

    /* 分类项样式适配 */
    .category-nav :deep(.category-item) {
      flex: 1;
      display: flex;
      align-items: center;
      padding: 0 20px;
      font-size: 14px;
      color: #303133;
      cursor: pointer;
      transition: all 0.3s ease;
      border-left: 3px solid transparent;
      justify-content: flex-start;
    }

    .category-nav :deep(.category-item:hover) {
      background: linear-gradient(90deg, #fff5f0 0%, #fff 100%);
      color: #ff6a00;
      border-left-color: #ff6a00;
    }

    .category-nav :deep(.category-item.active) {
      background: linear-gradient(90deg, #fff5f0 0%, #fff 100%);
      color: #ff6a00;
      border-left-color: #ff6a00;
    }

    /* 悬停面板定位 - 使用绝对定位，放在 carousel-section 级别 */
    .carousel-section :deep(.category-float-panel) {
      position: absolute;
      left: calc(200px + 20px); /* 分类栏宽度 + gap */
      top: 0;
      background: rgba(255, 255, 255, 0.95);
      backdrop-filter: blur(10px);
      box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
      border-radius: 12px;
      max-height: 500px;
      overflow-y: auto;
      z-index: 9999;
      margin-top: 25px; /* 调整偏移量，分类栏高度从400px增至450px，偏移从50px减至25px */
    }

    /* 二级分类列表样式 */
    .category-nav :deep(.level2-list) {
      background: transparent;
      border-right: none;
      padding: 10px 0;
    }

    /* 三级分类面板样式 */
    .category-nav :deep(.level3-panel) {
      padding: 15px;
      background: rgba(255, 255, 255, 0.5);
      border-radius: 8px;
    }

    /* 轮播图容器 */
    .carousel-container {
      flex: 1;
      position: relative;
    }

     .carousel-container :deep(.el-carousel) {
      border-radius: 20px;
      overflow: hidden;
      box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
    }
    
    .carousel-container :deep(.el-carousel__item) {
      transition: none !important;
    }
    
    .carousel-container :deep(.is-animating) {
      transition: none !important;
    }

    .carousel-container :deep(.el-carousel__indicators) {
      bottom: 20px;
    }

    .carousel-container :deep(.el-carousel__button) {
      width: 30px;
      height: 4px;
      border-radius: 2px;
      background: rgba(255, 255, 255, 0.5);
    }

    .carousel-container :deep(.el-carousel__indicator.is-active .el-carousel__button) {
      background: #fff;
    }

    .carousel-item {
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      height: 100%;
      color: #fff;
      text-align: center;
      position: relative;
    }

    .carousel-item::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(135deg, rgba(0,0,0,0.1) 0%, rgba(0,0,0,0.3) 100%);
      pointer-events: none;
      z-index: 1;
    }

    .carousel-item .banner-video,
    .carousel-item .banner-image,
    .carousel-item h2,
    .carousel-item p {
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      z-index: 2;
    }

    .carousel-item h2,
    .carousel-item p {
      position: relative;
      z-index: 1;
    }

    .carousel-item h2 {
      font-size: 48px;
      font-weight: bold;
      margin-bottom: 15px;
      text-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
      position: relative;
      z-index: 1;
    }

    .carousel-item p {
      font-size: 24px;
      opacity: 0.95;
      text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
      position: relative;
      z-index: 1;
    }

    .banner-image {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    /* 轮播视频样式 */
    .banner-video {
      width: 100% !important;
      height: 100% !important;
      object-fit: fill;
      display: block;
      vertical-align: top;
      margin: 0 !important;
      padding: 0 !important;
      line-height: 0;
    }

    /* 视频占位符 */
    .video-placeholder {
      display: flex;
      width: 100%;
      height: 100%;
      align-items: center;
      justify-content: center;
      background: #000;
      color: #fff;
      font-size: 18px;
      font-weight: bold;
    }

    .video-placeholder p {
      margin: 0;
      text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
    }

    /* 商品展示区 */
    .products-section {
      max-width: 1400px;
      margin: 40px auto;
      padding: 0 20px;
      position: relative;
      z-index: 1;
    }

    .section-title {
      margin-bottom: 30px;
      text-align: center;
    }

    .section-title h2 {
      font-size: 32px;
      font-weight: 700;
      color: #303133;
      margin-bottom: 10px;
      position: relative;
      display: inline-block;
    }

    .section-title .title-header {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 20px;
    }

    .section-title .clear-filter-btn {
      font-size: 16px;
      color: #ff6a00;
      cursor: pointer;
      transition: all 0.3s ease;
      font-weight: 500;
    }

    .section-title .clear-filter-btn:hover {
      color: #ff8533;
      text-decoration: underline;
    }

    .section-title h2::after {
      content: '';
      position: absolute;
      bottom: -8px;
      left: 50%;
      transform: translateX(-50%);
      width: 60px;
      height: 4px;
      background: linear-gradient(90deg, #ff6a00, #ff9500);
      border-radius: 2px;
    }

    .section-title :deep(.el-divider) {
      display: none;
    }

    /* 商品网格布局 */
    .products-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
      gap: 24px;
      margin-bottom: 40px;
    }

    /* 商品卡片 */
    .product-card {
      cursor: pointer;
      transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
      border-radius: 16px;
      border: none;
      overflow: hidden;
    }

    .product-card :deep(.el-card__body) {
      padding: 16px;
    }

    .product-card:hover {
      transform: translateY(-10px);
      box-shadow: 0 20px 40px rgba(0, 0, 0, 0.12);
    }

    .product-card :deep(.el-card__header) {
      padding: 0;
    }

    .product-image {
      width: 100%;
      height: 280px;
      overflow: hidden;
      background: linear-gradient(135deg, #1a1a1a 0%, #303133 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
    }

    .product-image::after {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: linear-gradient(to bottom, transparent 60%, rgba(0,0,0,0.02) 100%);
    }

    .product-image :deep(.el-image) {
      width: 100%;
      height: 100%;
      transition: transform 0.5s ease;
    }

    .product-card:hover .product-image :deep(.el-image) {
      transform: scale(1.08);
    }

    .image-placeholder,
    .image-error {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      height: 100%;
      color: #c0c4cc;
      background: linear-gradient(135deg, #f0f2f5 0%, #e4e7eb 100%);
    }

    /* 商品信息 */
    .product-info {
      padding: 12px 0;
    }

    .product-name {
      font-size: 15px;
      color: #303133;
      margin-bottom: 12px;
      height: 44px;
      line-height: 22px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      font-weight: 500;
    }

    .product-price {
      display: flex;
      align-items: baseline;
      gap: 10px;
      margin-bottom: 12px;
    }

    .current-price {
      font-size: 26px;
      color: #ff6a00;
      font-weight: 700;
    }

    .original-price {
      font-size: 14px;
      color: #909399;
      text-decoration: line-through;
    }

    .product-meta {
      display: flex;
      justify-content: space-between;
      font-size: 13px;
      color: #909399;
      padding-top: 10px;
      border-top: 1px solid #f0f0f0;
    }

    .product-meta span {
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .product-meta span:first-child {
      color: #ffb800;
    }

    .product-card :deep(.el-card__footer) {
      padding: 12px 16px;
      background: #fafafa;
      border-top: none;
    }

    .product-card :deep(.el-card__footer .el-button) {
      background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
      border: none;
      font-weight: 500;
      transition: all 0.3s;
    }

    .product-card :deep(.el-card__footer .el-button:hover) {
      transform: scale(1.02);
      box-shadow: 0 4px 15px rgba(255, 106, 0, 0.4);
    }

    /* 分页组件样式 */
    .pagination-wrapper {
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: 40px;
      padding: 30px 20px;
      background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.7) 100%);
      backdrop-filter: blur(10px);
      border-radius: 16px;
      box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
    }

    .pagination-wrapper :deep(.el-pagination) {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .pagination-wrapper :deep(.el-pagination__total) {
      font-size: 14px;
      color: #606266;
      font-weight: 500;
    }

    .pagination-wrapper :deep(.el-pager li) {
      border-radius: 8px;
      transition: all 0.3s ease;
    }

    .pagination-wrapper :deep(.el-pager li.is-active) {
      background: linear-gradient(135deg, #ff6a00 0%, #ff9500 100%);
      color: #fff;
    }

    .pagination-wrapper :deep(.el-pager li:hover) {
      background: rgba(255, 106, 0, 0.1);
    }

    .pagination-wrapper :deep(.btn-prev),
    .pagination-wrapper :deep(.btn-next) {
      border-radius: 8px;
      transition: all 0.3s ease;
    }

    .pagination-wrapper :deep(.btn-prev:hover),
    .pagination-wrapper :deep(.btn-next:hover) {
      background: rgba(255, 106, 0, 0.1);
      color: #ff6a00;
    }

    .pagination-wrapper :deep(.el-pagination__jump) {
      margin-left: 10px;
    }

    .pagination-wrapper :deep(.el-input__wrapper) {
      border-radius: 8px;
      transition: all 0.3s ease;
    }

    .pagination-wrapper :deep(.el-input__wrapper:hover),
    .pagination-wrapper :deep(.el-input__wrapper.is-focus) {
      border-color: #ff6a00;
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
    @media (max-width: 1200px) {
      .products-grid {
        grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
      }

      .category-nav {
        width: 180px;
      }

      .category-item {
        font-size: 13px;
        padding: 0 15px;
      }
    }

    /* 平板端：隐藏视频，保留分类栏 */
    @media (max-width: 1024px) {
      .carousel-section {
        flex-direction: column;
      }

      .carousel-content {
        flex-direction: column;
        height: auto;
      }

      .vip-card-wrapper {
        width: 100%;
        height: auto;
      }
    }

    @media (max-width: 768px) {
      .header-background {
        height: 200px;
        padding: 15px 20px;
      }

      .header {
        padding: 0 20px;
        margin-top: 136px;
      }

      .header-content {
        flex-wrap: wrap;
      }

      .nav-menu {
        display: none;
      }

      .mobile-nav {
        display: flex;
      }

      .products-section {
        padding-bottom: 70px;
      }

      .search-input {
        width: 200px;
      }

      .search-input :deep(.el-input__wrapper) {
        padding: 6px 15px;
      }

      .search-input :deep(.el-input__inner) {
        font-size: 14px;
        height: 24px;
      }

      .header-actions {
        gap: 10px;
      }

      .user-info-section {
        padding: 8px 14px;
        gap: 8px;
      }

      .user-avatar-small {
        width: 40px;
        height: 40px;
      }

      .user-info-text {
        gap: 1px;
      }

      .user-nickname {
        font-size: 13px;
      }

      /* 移动端隐藏分类栏和视频轮播 */
      .category-nav {
        display: none;
      }

      .carousel-container {
        display: none;
      }

      .carousel-section {
        padding: 0 15px;
      }

      .carousel-item h2 {
        font-size: 32px;
      }

      .carousel-item p {
        font-size: 18px;
      }

      .products-grid {
        grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
        gap: 16px;
      }

      .mobile-nav {
        display: flex;
      }
    }
</style> 