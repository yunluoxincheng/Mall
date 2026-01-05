<template>
    <div class="login-page">
      <!-- 毛玻璃登录面板 -->
      <div class="login-card">
        <h2 class="login-title">电子商城登录</h2>
        <el-form 
            ref="loginForm" 
            :model="form" 
            :rules="rules"
            @submit.prevent="handleLogin"
        >
          <el-form-item prop="username" class="form-item">
            <el-input
                v-model="form.username"
                size="large"
                placeholder="请输入用户名或邮箱"
            >
                <template #prefix>
                    <el-icon><User /></el-icon>
                </template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password" class="form-item">
            <el-input
                v-model="form.password"
                type="password"
                size="large"
                show-password
                placeholder="请输入密码"
            >
                <template #prefix>
                    <el-icon><Lock /></el-icon>
                </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button 
                type="primary" 
                size="large" 
                class="login-btn"
                :loading="loading"
                @click="handleLogin"
            >
              立即登录
            </el-button>
          </el-form-item>
        </el-form>
        <div class="login-footer">
          <a href="javascript:;">忘记密码？</a>
          <a href="javascript:;" @click="goToRegister">还未注册？立即注册</a>
        </div>
      </div>
    </div>
</template>

<script setup>
    import { User,Lock } from '@element-plus/icons-vue'
    import { ref, reactive } from 'vue'
    import {login} from '@/api/manager'
    import { ElNotification } from 'element-plus'
    import { useRouter } from 'vue-router'
    import Cookies from 'js-cookie'

    const router = useRouter()
    const loginForm = ref()
    const loading = ref(false)
    
    const form = reactive({
        username: '',
        password: ''
    })

    const rules = reactive({
        username: [
            { required: true, message: '用户名不能为空', trigger: 'blur' },
            { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '密码不能为空', trigger: 'blur' },
            { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
        ]
    })

    const open4 = () => {
    
  }

    const handleLogin = () => {
        loginForm.value?.validate((valid) => {
            if (!valid) {
                console.log("表单验证失败")
                ElNotification({
                    title: '提示',
                    message: '请正确填写用户名和密码',
                    type: 'warning',
                    duration: 2000,
                    offset: 50
                })
                return false
            } 
            loading.value = true
            console.log('表单验证成功，开始登录请求')
            console.log('用户名:', form.username)
            
            login(form.username, form.password)
            .then(res => {
                console.log('登录API响应:', res)
                
                // 检查响应结构
                if (!res || !res.data) {
                    console.error('响应数据格式错误')
                    ElNotification({
                        title: '错误',
                        message: '服务器响应异常',
                        type: 'error',
                        duration: 3000,
                        offset: 50
                    })
                    loading.value = false
                    return
                }
                
                const { data } = res
                console.log('解析后的数据:', data)
                
                // 检查登录是否成功
                if (!data.success) {
                    console.error('登录失败:', data.message)
                    ElNotification({
                        title: '登录失败',
                        message: data.message || '登录失败',
                        type: 'error',
                        duration: 3000,
                        offset: 50
                    })
                    loading.value = false
                    return
                }
                
                // 检查是否有用户数据
                if (!data.data || !data.data.token) {
                    console.error('未获取到token')
                    ElNotification({
                        title: '错误',
                        message: '登录失败，未获取到身份信息',
                        type: 'error',
                        duration: 3000,
                        offset: 50
                    })
                    loading.value = false
                    return
                }
                
                console.log('用户角色:', data.data.role)
                console.log('登录响应完整数据:', data.data)
                
                // 保存 token 和用户信息到 Cookie
                console.log('开始保存登录信息到Cookie')
                
                const userInfoToSave = {
                    userId: data.data.userId,
                    username: data.data.username,
                    nickname: data.data.nickname,
                    role: data.data.role,
                    avatar: data.data.avatar  // 头像单独存储
                }
                console.log('准备保存的用户信息:', userInfoToSave)
                
                // Cookie 仅存储小量数据（不包含头像）
                const cookieInfo = {
                    userId: data.data.userId,
                    username: data.data.username,
                    nickname: data.data.nickname,
                    role: data.data.role
                }
                
                const cookieOptions = {
                    expires: 7,  // 7天
                    path: '/'
                }
                
                // 设置 token
                Cookies.set('admin_token', data.data.token, cookieOptions)
                console.log('Token 已保存')
                
                // Cookie 中保存不包含头像的用户信息
                Cookies.set('admin_info', JSON.stringify(cookieInfo), cookieOptions)
                console.log('Cookie 中的用户信息已保存')
                
                // 头像单独存储到 localStorage（支持更大数据）
                if (data.data.avatar) {
                    localStorage.setItem('user_avatar', data.data.avatar)
                    console.log('头像已保存到 localStorage')
                }
                
                // 验证
                console.log('Cookie 中的用户信息:', Cookies.get('admin_info'))
                console.log('localStorage 中的头像长度:', localStorage.getItem('user_avatar')?.length)
                
                ElNotification({
                    title: '成功',
                    message: `欢迎回来，${data.data.nickname || data.data.username}！`,
                    type: 'success',
                    duration: 2000,
                    offset: 50
                })
                
                // 跳转到首页或管理后台
                console.log('准备跳转到首页')
                setTimeout(() => {
                    router.push('/')
                }, 1000)
            })
            .catch(err => {
                //请求失败的结果
                console.error("登录请求失败:", err)
                console.error("错误详情:", err.response)
                
                let message = '登录失败，请检查用户名和密码'
                
                if (err.response) {
                    // 服务器返回错误响应
                    if (err.response.data && err.response.data.message) {
                        message = err.response.data.message
                    } else if (err.response.status === 401) {
                        message = '用户名或密码错误'
                    } else if (err.response.status === 500) {
                        message = '服务器错误，请稍后重试'
                    }
                } else if (err.request) {
                    // 请求已发送但没有收到响应
                    message = '网络错误，请检查网络连接'
                } else {
                    // 其他错误
                    message = err.message || '登录失败'
                }
                
                ElNotification({
                  title: '错误',
                  message: message,
                  type: 'error',
                  duration: 3000,
                  offset: 50,
                  customClass: 'login-notification'
                })
            })
            .finally(() => {
                loading.value = false
            })
        })
    }

    const goToRegister = () => {
        router.push('/register')
    }


</script>

<style scoped>
    /* 全局样式重置 */
    * {
      margin: 0;
      padding: 0;
      box-sizing: border-box;
      font-family: "Microsoft YaHei", sans-serif;
    }

    /* 页面容器：承载背景图片和登录面板 */
    .login-page {
      position: fixed;
      top: 0;
      left: 0;
      width: 100vw !important;
      height: 100vh !important;
      margin: 0;
      padding: 0;
      /* 自定义背景图片：使用项目assets目录中的图片 */
      background: url("@/assets/ai.jpg") no-repeat center center fixed;
      background-size: cover; /* 背景图片铺满容器 */
      display: flex;
      justify-content: center;
      align-items: center;
      /* 背景轻微模糊，提升层次感 */
      backdrop-filter: blur(2px);
      z-index: 100; /* 降低z-index，确保弹窗能显示 */
    }

    /* 背景遮罩：降低背景亮度，突出登录面板 */
    .login-page::before {
      content: "";
      position: absolute;
      top: 0;
      left: 0;
      width: 100%;
      height: 100%;
      margin: 0;
      padding: 0;
      background-color: rgba(0, 0, 0, 0.4); /* 黑色半透明遮罩，可调整透明度 */
      z-index: 1;
    }

    /* 毛玻璃登录面板核心样式 */
    .login-card {
      width: 100%;
      max-width: 420px;
      padding: 40px 30px;
      background: rgba(255, 255, 255, 0.05); /* 白色半透明，实现毛玻璃基础效果 */
      backdrop-filter: blur(12px); /* 毛玻璃核心属性：模糊背景 */
      -webkit-backdrop-filter: blur(12px); /* 兼容webkit内核浏览器 */
      border: 1px solid rgba(255, 255, 255, 0.2); /* 白色细边框，增强毛玻璃质感 */
      border-radius: 16px; /* 圆角面板，更美观 */
      box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15); /* 阴影效果，提升立体感 */
      position: relative;
      z-index: 2; /* 高于背景遮罩 */
      /* 面板进入动画：从下方淡入+上移 */
      animation: cardFadeIn 0.8s ease-in-out;
    }

    /* 登录面板标题样式 */
    .login-title {
      text-align: center;
      color: #fff;
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 30px;
      letter-spacing: 2px;
    }

    /* 表单项目样式（输入框+标签） */
    .form-item {
      margin-bottom: 25px;
    }

    .form-item label {
      display: block;
      color: #f0f0f0;
      font-size: 14px;
      margin-bottom: 8px;
      letter-spacing: 1px;
    }

    .form-item input {
      width: 100%;
      height: 48px;
      padding: 0 15px;
      background: rgba(255, 255, 255, 0.08);
      backdrop-filter: blur(4px);
      border: 1px solid rgba(255, 255, 255, 0.1);
      border-radius: 8px;
      color: #fff;
      font-size: 16px;
      outline: none;
      /* 输入框聚焦动画：边框变色+缩放 */
      transition: all 0.3s ease;
    }

    /* 输入框聚焦样式 */
    .form-item input:focus {
      border-color: #409eff; /* 蓝色聚焦边框，可自定义 */
      box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
      transform: translateY(-2px); /* 轻微上移，增强交互感 */
    }

    /* 占位符文字样式 */
    .form-item input::placeholder {
      color: rgba(255, 255, 255, 0.5);
      font-size: 14px;
    }

    /* el-input组件样式覆盖，使其与普通input一致 */
    .form-item :deep(.el-input) {
      width: 100%;
    }

    .form-item :deep(.el-input__wrapper) {
      width: 100%;
      height: 48px;
      padding: 0 15px;
      background: rgba(255, 255, 255, 0.08) !important;
      backdrop-filter: blur(4px);
      border: 1px solid rgba(255, 255, 255, 0.1) !important;
      border-radius: 8px !important;
      box-shadow: none !important;
    }

    .form-item :deep(.el-input__inner) {
      color: #fff !important;
      font-size: 16px;
      background: transparent !important;
    }

    .form-item :deep(.el-input__inner::placeholder) {
      color: rgba(255, 255, 255, 0.5) !important;
      font-size: 14px;
    }

    .form-item :deep(.el-input__icon) {
      color: rgba(255, 255, 255, 0.5) !important;
    }

    /* el-input聚焦样式 */
    .form-item :deep(.el-input__wrapper.is-focus) {
      border-color: #409eff !important;
      box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2) !important;
      transform: translateY(-2px);
    }

    .form-item :deep(.el-input__wrapper:hover) {
      border-color: rgba(255, 255, 255, 0.2) !important;
    }


/* //------------------------------------------------------------------------- */


    /* 登录按钮样式 */
    .login-btn {
      width: 100%;
      height: 50px;
      background: #409eff; /* 按钮主色，可自定义 */
      color: #fff;
      border: none;
      border-radius: 8px;
      font-size: 16px;
      font-weight: 600;
      cursor: pointer;
      /* 按钮 hover 动画 */
      transition: all 0.3s ease;
      margin-bottom: 20px;
    }

    .login-btn:hover {
      background: #3390e6; /* 按钮 hover 深色 */
      transform: translateY(-2px); /* 轻微上移 */
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3); /* 阴影扩散 */
    }

    /* 底部链接样式（注册/忘记密码） */
    .login-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .login-footer a {
      color: #f0f0f0;
      font-size: 13px;
      text-decoration: none;
      /* 链接 hover 动画 */
      transition: color 0.3s ease;
    }

    .login-footer a:hover {
      color: #409eff; /* 链接 hover 变色 */
      text-decoration: underline;
    }

    /* 登录面板动画：从下方淡入上移 */
    @keyframes cardFadeIn {
      0% {
        opacity: 0;
        transform: translateY(50px); /* 初始位置在下方50px */
      }
      100% {
        opacity: 1;
        transform: translateY(0); /* 最终位置归位 */
      }
    }

    /* 响应式适配：移动端缩小面板内边距 */
    @media (max-width: 480px) {
      .login-card {
        padding: 30px 20px;
        margin: 0 20px;
      }

      .login-title {
        font-size: 24px;
      }
    }
  </style>