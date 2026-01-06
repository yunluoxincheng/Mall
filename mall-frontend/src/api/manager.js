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
export function getPointsRecords(pageNum = 1, pageSize = 10) {
    return axios.get('/points/records', { params: { pageNum, pageSize } })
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
