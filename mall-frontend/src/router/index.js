import { createRouter, createWebHashHistory } from "vue-router";
import Home from "@/pages/home.vue"
import About from "@/pages/about.vue"
import NotFound from "@/pages/404.vue"
import Login from "@/pages/Login.vue"
import Register from "@/pages/Register.vue"
import NetworkTest from "@/pages/NetworkTest.vue"
import Cart from "@/pages/Cart.vue"
import Checkout from "@/pages/Checkout.vue"
import Orders from "@/pages/Orders.vue"
import Profile from "@/pages/Profile.vue"
import ProductDetail from "@/pages/ProductDetail.vue"
import VipCenterPage from "@/pages/VipCenterPage.vue"
import PointsRecords from "@/pages/PointsRecords.vue"
import PointsExchange from "@/pages/PointsExchange.vue"
import PointsExchangeRecords from "@/pages/PointsExchangeRecords.vue"
import SearchResults from "@/pages/SearchResults.vue"
import CouponCenter from "@/pages/CouponCenter.vue"
import Favorites from "@/pages/Favorites.vue"
import ProfileEdit from "@/pages/ProfileEdit.vue"
import OrderManagement from "@/pages/admin/OrderManagement.vue"

const routes = [
    {
        path: "/",
        name: "home",
        component: Home,
        meta: { title: "首页" }
    },
    {
        path: "/about",
        name: "about",
        component: About,
        meta: { title: "关于" }
    },
    {
        path: "/login",
        name: "login",
        component: Login,
        meta: { title: "登录", requiresAuth: false }
    },
    {
        path: "/register",
        name: "register",
        component: Register,
        meta: { title: "注册", requiresAuth: false }
    },
    {
        path: "/network-test",
        name: "network-test",
        component: NetworkTest,
        meta: { title: "网络测试" }
    },
    {
        path: "/cart",
        name: "cart",
        component: Cart,
        meta: { title: "购物车" }
    },
    {
        path: "/checkout",
        name: "checkout",
        component: Checkout,
        meta: { title: "确认订单" }
    },
    {
        path: "/orders",
        name: "orders",
        component: Orders,
        meta: { title: "我的订单" }
    },
    {
        path: "/profile",
        name: "profile",
        component: Profile,
        meta: { title: "我的" }
    },
    {
        path: "/profile/edit",
        name: "profile-edit",
        component: ProfileEdit,
        meta: { title: "个人中心" }
    },
    {
        path: "/product/:id",
        name: "product-detail",
        component: ProductDetail,
        meta: { title: "商品详情" }
    },
    {
        path: "/vip-center",
        name: "vip-center",
        component: VipCenterPage,
        meta: { title: "会员中心" }
    },
    {
        path: "/points-records",
        name: "points-records",
        component: PointsRecords,
        meta: { title: "积分记录" }
    },
    {
        path: "/my-coupons",
        name: "my-coupons",
        component: CouponCenter,
        meta: { title: "我的优惠券" }
    },
    {
        path: "/points-exchange",
        name: "points-exchange",
        component: PointsExchange,
        meta: { title: "积分兑换" }
    },
    {
        path: "/points-exchange-records",
        name: "points-exchange-records",
        component: PointsExchangeRecords,
        meta: { title: "兑换记录" }
    },
    {
        path: "/search",
        name: "search",
        component: SearchResults,
        meta: { title: "搜索结果" }
    },
    {
        path: "/coupon-center",
        name: "coupon-center",
        component: CouponCenter,
        meta: { title: "优惠券中心" }
    },
    {
        path: "/favorites",
        name: "favorites",
        component: Favorites,
        meta: { title: "我的收藏" }
    },
    {
        path: "/admin/dashboard",
        name: "admin-dashboard",
        redirect: "/admin/orders"
    },
    {
        path: "/admin/orders",
        name: "admin-orders",
        component: OrderManagement,
        meta: { title: "订单管理" }
    },
    {
        path: "/admin/products",
        name: "admin-products",
        component: () => import("@/pages/admin/ProductManagement.vue"),
        meta: { title: "商品管理" }
    },
    {
        path: "/admin/users",
        name: "admin-users",
        component: () => import("@/pages/admin/UserManagement.vue"),
        meta: { title: "用户管理" }
    },
    {
        path: "/admin/coupons",
        name: "admin-coupons",
        component: () => import("@/pages/admin/CouponManagement.vue"),
        meta: { title: "优惠券管理" }
    },
    {
        path: "/admin/points-exchange",
        name: "admin-points-exchange",
        component: () => import("@/pages/admin/PointsExchangeManagement.vue"),
        meta: { title: "积分兑换管理" }
    },
    {
        path: "/admin/products/new",
        name: "admin-product-new",
        component: () => import("@/pages/admin/ProductForm.vue"),
        meta: { title: "新增商品" }
    },
    {
        path: "/admin/products/edit/:id",
        name: "admin-product-edit",
        component: () => import("@/pages/admin/ProductForm.vue"),
        meta: { title: "编辑商品" }
    },
    {
        path: "/:pathMatch(.*)*",
        name: "not-found",
        component: NotFound,
        meta: { title: "404" }
    },
]

const router = createRouter({
    history: createWebHashHistory(),
    routes,
})

// Set page title
router.beforeEach((to) => {
    if (to.meta.title) {
        document.title = `${to.meta.title} | 电子商城`
    }
    
    // Check admin routes require admin token
    if (to.path.startsWith('/admin/')) {
        const adminToken = document.cookie.split('; ').find(row => row.startsWith('admin_token='))
        if (!adminToken) {
            // Redirect to login if no admin token
            return '/login'
        }
    }
})

export default router;