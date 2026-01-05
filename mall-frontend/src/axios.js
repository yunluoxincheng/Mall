import axios from "axios";
import Cookies from "js-cookie";

const service = axios.create({
    baseURL: "/api"
})

// 请求拦截器：自动添加 token
service.interceptors.request.use(
    config => {
        const token = Cookies.get('admin_token')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.error('请求错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器：统一处理错误
service.interceptors.response.use(
    response => {
        return response
    },
    error => {
        if (error.response) {
            // 401 未授权，跳转到登录页
            if (error.response.status === 401) {
                Cookies.remove('admin_token', { path: '/' })
                Cookies.remove('admin_info', { path: '/' })
                // 使用全局事件总线或Vue实例进行路由导航
                // 优先使用Vue Router，如果不可用则使用hash
                if (typeof window !== 'undefined' && window.router) {
                    window.router.push('/login')
                } else {
                    // 确保跳转到带hash的登录页
                    window.location.hash = '#/login'
                }
            }
        }
        return Promise.reject(error)
    }
)

export default service;