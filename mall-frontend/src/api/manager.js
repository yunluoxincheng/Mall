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
    if (status) {
        params.status = status
    }
    return axios.get('/coupon/my', { params })
}

export function getAvailableCoupons(amount) {
    return axios.get('/coupon/available', { params: { amount } })
}

export function calculateCouponDiscount(userCouponId, amount) {
    return axios.post('/coupon/calculate', { userCouponId, amount })
}
