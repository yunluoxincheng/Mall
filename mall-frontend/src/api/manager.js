import axios from "../axios";

export function login(username, password) {
    return axios.post('/user/login', {
        username,
        password
    })
}

export function register(data) {
    return axios.post('/user/register', data)
}

export function getUserInfo() {
    return axios.get('/user/info')
}

export function updateUserInfo(data) {
    return axios.put('/user/info', data)
}

// 购物车 API
export function getCartList() {
    return axios.get('/cart/list')
}

export function addToCart(data) {
    return axios.post('/cart/add', data)
}

export function updateCartItem(cartId, data) {
    return axios.put(`/cart/${cartId}`, data)
}

export function deleteCartItem(cartId) {
    return axios.delete(`/cart/${cartId}`)
}

export function batchDeleteCartItems(cartIds) {
    return axios.delete('/cart/batch', { 
        data: cartIds,
        headers: {
            'Content-Type': 'application/json'
        }
    })
}

export function selectAll(selected) {
    return axios.put(`/cart/selectAll/${selected}`)
}

// 订单 API
export function getOrderPage(params) {
    return axios.get('/order/page', { params })
}

export function getOrderDetail(orderId) {
    return axios.get(`/order/${orderId}`)
}

export function createOrder(data) {
    return axios.post('/order/create', data)
}

export function cancelOrder(orderId) {
    return axios.put(`/order/${orderId}/cancel`)
}

export function payOrder(orderId, paymentMethod) {
    return axios.put(`/order/${orderId}/pay`, null, { params: { paymentMethod } })
}

export function confirmOrder(orderId) {
    return axios.put(`/order/${orderId}/confirm`)
}

export function deleteOrder(orderId) {
    return axios.delete(`/order/${orderId}`)
}

// 会员模块 API
export function getAllMemberLevels() {
    return axios.get('/member/levels')
}

export function getMemberLevel() {
    return axios.get('/member/level')
}

export function getMemberDiscount() {
    return axios.get('/member/discount')
}

// 积分模块 API
export function getPointsRecords(pageNum = 1, pageSize = 10, type = null, month = null) {
    const params = { pageNum, pageSize }
    if (type !== null && type !== '') {
        params.type = type
    }
    if (month !== null && month !== '') {
        params.month = month
    }
    return axios.get('/points/records/page', { params })
}

export function getPointsExchangeProducts(pageNum = 1, pageSize = 10) {
    return axios.get('/points/exchange/products', { params: { pageNum, pageSize } })
}

export function exchangePointsProduct(exchangeData) {
    return axios.post('/points/exchange/exchange', exchangeData)
}

export function getPointsExchangeRecords(pageNum = 1, pageSize = 10) {
    return axios.get('/points/exchange/records', { params: { pageNum, pageSize } })
}

export function getPointsExchangeDetail(exchangeId) {
    return axios.get(`/points/exchange/detail/${exchangeId}`)
}

// 优惠券模块 API
export function getCouponTemplates(pageNum = 1, pageSize = 10) {
    return axios.get('/coupon/templates', { params: { pageNum, pageSize } })
}

export function receiveCoupon(templateId) {
    return axios.post(`/coupon/receive/${templateId}`)
}

export function getMyCoupons(status = '', pageNum = 1, pageSize = 10) {
    const params = { pageNum, pageSize }
    // 修复：status 可能为 0（未使用），需要用 !== '' 来判断
    if (status !== '') {
        params.status = status
    }
    return axios.get('/coupon/my', { params })
}

export function getAvailableCoupons(orderAmount) {
    return axios.get('/coupon/available', { params: { orderAmount } })
}

export function calculateCouponDiscount(userCouponId, orderAmount) {
    return axios.post('/coupon/calculate', { userCouponId, orderAmount })
}

// ==================== 管理端优惠券API ====================

/**
 * 获取优惠券模板列表（管理端）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @param {string} params.name - 优惠券名称（可选）
 * @param {string} params.type - 优惠券类型（可选）
 * @param {number} params.status - 状态（可选）
 * @returns {Promise}
 */
export function getCouponTemplatesAdmin(params) {
    return axios.get('/admin/coupon/templates', { params })
}

/**
 * 获取优惠券模板详情
 * @param {number} id - 模板ID
 * @returns {Promise}
 */
export function getCouponTemplateDetail(id) {
    return axios.get(`/admin/coupon/template/${id}`)
}

/**
 * 创建优惠券模板
 * @param {Object} data - 优惠券模板数据
 * @returns {Promise}
 */
export function createCouponTemplate(data) {
    return axios.post('/admin/coupon/template', data)
}

/**
 * 更新优惠券模板
 * @param {Object} data - 优惠券模板数据
 * @returns {Promise}
 */
export function updateCouponTemplate(data) {
    return axios.put('/admin/coupon/template', data)
}

/**
 * 更新优惠券模板上下架状态
 * @param {number} id - 模板ID
 * @param {number} status - 状态：0=下架，1=上架
 * @returns {Promise}
 */
export function updateCouponTemplateStatus(id, status) {
    return axios.put(`/admin/coupon/template/${id}/status`, null, {
        params: { status }
    })
}

/**
 * 删除优惠券模板
 * @param {number} id - 模板ID
 * @returns {Promise}
 */
export function deleteCouponTemplate(id) {
    return axios.delete(`/admin/coupon/template/${id}`)
}

/**
 * 获取优惠券统计数据
 * @param {number} templateId - 模板ID（可选，不传则返回全局统计）
 * @returns {Promise}
 */
export function getCouponStatistics(templateId) {
    return axios.get('/admin/coupon/statistics', {
        params: templateId ? { templateId } : undefined
    })
}

/**
 * 获取优惠券使用记录
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getCouponUsageLogs(params) {
    return axios.get('/admin/coupon/usage-logs', { params })
}

// 评论模块 API
export function getCommentsByProductId(productId, pageNum = 1, pageSize = 10) {
    return axios.get(`/comment/product/${productId}`, { params: { pageNum, pageSize } })
}

export function createComment(data) {
    return axios.post('/comment/create', data)
}

export function deleteComment(commentId) {
    return axios.delete(`/comment/${commentId}`)
}

// 收藏模块 API
export function addFavorite(productId) {
    return axios.post(`/favorite/add/${productId}`)
}

export function removeFavorite(productId) {
    return axios.delete(`/favorite/remove/${productId}`)
}

export function toggleFavorite(productId) {
    return axios.post(`/favorite/toggle/${productId}`)
}

export function isFavorited(productId) {
    return axios.get(`/favorite/check/${productId}`)
}

export function getFavorites(pageNum = 1, pageSize = 10) {
    return axios.get('/favorite/page', { params: { pageNum, pageSize } })
}

// 签到模块 API
export function signIn() {
    return axios.post('/signin/do')
}

export function getSignInStatus() {
    return axios.get('/signin/status')
}

export function getContinuousDays() {
    return axios.get('/signin/continuous')
}

// 收货地址模块 API
export function addAddress(data) {
    return axios.post('/address', data)
}

export function getAddressList() {
    return axios.get('/address/list')
}

export function updateAddress(id, data) {
    return axios.put(`/address/${id}`, data)
}

export function deleteAddress(id) {
    return axios.delete(`/address/${id}`)
}

export function setDefaultAddress(id) {
    return axios.put(`/address/${id}/default`)
}

// ==================== 分类模块 API ====================

/**
 * 获取分类树
 * @returns {Promise} 返回包含完整三级分类树的数据
 */
export function getCategoryTree() {
    return axios.get('/category/tree')
}

/**
 * 获取分类详情
 * @param {number} id - 分类ID
 * @returns {Promise} 返回分类详细信息
 */
export function getCategoryDetail(id) {
    return axios.get(`/category/${id}`)
}

/**
 * 获取分类面包屑路径
 * @param {number} id - 分类ID
 * @returns {Promise} 返回从顶级到当前分类的路径数组
 */
export function getCategoryBreadcrumb(id) {
    return axios.get(`/category/breadcrumb/${id}`)
}

/**
 * 按分类获取商品列表
 * @param {number} categoryId - 分类ID
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @returns {Promise} 返回分页商品列表
 */
export function getCategoryProducts(categoryId, params = {}) {
    return axios.get('/product/page', {
        params: { ...params, categoryId }
    })
}

// ==================== 管理端商品管理 API ====================

/**
 * 分页查询商品列表（管理端）
 * @param {Object} params - 查询参数
 * @param {number} params.pageNum - 页码
 * @param {number} params.pageSize - 每页大小
 * @param {string} params.name - 商品名称（可选，模糊搜索）
 * @param {number} params.categoryId - 分类ID（可选）
 * @param {number} params.status - 状态（可选，0=下架，1=上架）
 * @returns {Promise} 返回分页商品列表
 */
export function getProductListAdmin(params) {
    return axios.get('/admin/products', { params })
}

/**
 * 获取商品详情（管理端）
 * @param {number} id - 商品ID
 * @returns {Promise} 返回商品详细信息
 */
export function getProductDetailAdmin(id) {
    return axios.get(`/admin/products/${id}`)
}

/**
 * 新增商品
 * @param {Object} data - 商品数据
 * @param {string} data.name - 商品名称（必填）
 * @param {string} data.subtitle - 商品副标题
 * @param {string} data.description - 商品描述
 * @param {number} data.originalPrice - 原价
 * @param {number} data.price - 售价（必填）
 * @param {number} data.stock - 库存
 * @param {string} data.image - 主图URL
 * @param {string} data.images - 多图URL（逗号分隔）
 * @param {number} data.categoryId - 分类ID（必填）
 * @param {string} data.brand - 品牌
 * @returns {Promise}
 */
export function createProduct(data) {
    return axios.post('/admin/products', data)
}

/**
 * 更新商品
 * @param {number} id - 商品ID
 * @param {Object} data - 商品数据
 * @returns {Promise}
 */
export function updateProduct(id, data) {
    return axios.put(`/admin/products/${id}`, data)
}

/**
 * 删除商品
 * @param {number} id - 商品ID
 * @returns {Promise}
 */
export function deleteProduct(id) {
    return axios.delete(`/admin/products/${id}`)
}

/**
 * 更新商品状态
 * @param {number} id - 商品ID
 * @param {number} status - 状态：0=下架，1=上架
 * @returns {Promise}
 */
export function updateProductStatus(id, status) {
    return axios.put(`/admin/products/${id}/status`, null, {
        params: { status }
    })
}

/**
 * 更新商品库存
 * @param {number} id - 商品ID
 * @param {number} stock - 库存数量
 * @returns {Promise}
 */
export function updateProductStock(id, stock) {
    return axios.put(`/admin/products/${id}/stock`, null, {
        params: { stock }
    })
}

// ==================== 图片上传 API ====================

/**
 * 上传单张图片
 * @param {File} file - 图片文件
 * @param {string} type - 图片类型（products/avatars）
 * @returns {Promise} 返回图片URL等信息
 */
export function uploadImage(file, type = 'products') {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', type)

    return axios.post('/upload/image', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 上传多张图片
 * @param {File[]} files - 图片文件数组
 * @param {string} type - 图片类型（目前仅支持products）
 * @returns {Promise} 返回图片URL数组等信息
 */
export function uploadImages(files, type = 'products') {
    const formData = new FormData()
    files.forEach(file => formData.append('files', file))
    formData.append('type', type)

    return axios.post('/upload/images', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

/**
 * 删除图片
 * @param {string} relativePath - 图片相对路径
 * @returns {Promise}
 */
export function deleteImage(relativePath) {
    return axios.delete('/upload/image', {
        params: { path: relativePath }
    })
}

// ==================== 管理端订单管理 API ====================

/**
 * 分页查询订单列表（管理端）
 * @param {Object} params - 查询参数
 * @returns {Promise}
 */
export function getOrderListAdmin(params) {
    return axios.get('/admin/orders', { params })
}

/**
 * 获取订单详情（管理端）
 * @param {number} id - 订单ID
 * @returns {Promise}
 */
export function getOrderDetailAdmin(id) {
    return axios.get(`/admin/orders/${id}`)
}

/**
 * 更新订单状态（管理端）
 * @param {number} id - 订单ID
 * @param {number} status - 订单状态
 * @returns {Promise}
 */
export function updateOrderStatus(id, status) {
    return axios.put(`/admin/orders/${id}/status`, null, {
        params: { status }
    })
}

/**
 * 取消订单（管理端）
 * @param {number} id - 订单ID
 * @returns {Promise}
 */
export function cancelOrderAdmin(id) {
    return axios.put(`/admin/orders/${id}/cancel`)
}
