<template>
    <div class="register-page">
      <!-- 毛玻璃注册面板 -->
      <div class="register-card">
        <h2 class="register-title">电子商城注册</h2>
        <el-form 
            ref="registerForm" 
            :model="form" 
            :rules="rules"
            @submit.prevent="handleRegister"
        >
          <el-form-item prop="username" class="form-item">
            <el-input
                v-model="form.username"
                size="large"
                placeholder="请输入用户名（3-20字符）"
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
                placeholder="请输入密码（6-20字符）"
            >
                <template #prefix>
                    <el-icon><Lock /></el-icon>
                </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword" class="form-item">
            <el-input
                v-model="form.confirmPassword"
                type="password"
                size="large"
                show-password
                placeholder="请再次输入密码"
            >
                <template #prefix>
                    <el-icon><Lock /></el-icon>
                </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="nickname" class="form-item">
            <el-input
                v-model="form.nickname"
                size="large"
                placeholder="请输入昵称"
            >
                <template #prefix>
                    <el-icon><Avatar /></el-icon>
                </template>
            </el-input>
          </el-form-item>

          <!-- 头像上传 -->
          <el-form-item prop="avatar" class="form-item avatar-upload-item">
            <div class="avatar-upload-container">
              <div class="avatar-preview">
                <el-avatar :size="80" :src="avatarPreview" class="preview-avatar">
                  <el-icon :size="40"><UserFilled /></el-icon>
                </el-avatar>
              </div>
              <div class="avatar-upload-actions">
                <el-upload
                  class="avatar-uploader"
                  :show-file-list="false"
                  :auto-upload="false"
                  :on-change="handleAvatarChange"
                  accept="image/*"
                >
                  <el-button size="small" type="primary" plain>
                    <el-icon><Upload /></el-icon>
                    选择头像
                  </el-button>
                </el-upload>
                <div class="avatar-hint">支持 JPG/PNG 格式</div>
              </div>
            </div>
          </el-form-item>

          <el-form-item prop="email" class="form-item">
            <el-input
                v-model="form.email"
                size="large"
                placeholder="请输入邮箱（选填）"
            >
                <template #prefix>
                    <el-icon><Message /></el-icon>
                </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="phone" class="form-item">
            <el-input
                v-model="form.phone"
                size="large"
                placeholder="请输入手机号（选填）"
            >
                <template #prefix>
                    <el-icon><Phone /></el-icon>
                </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button 
                type="primary" 
                size="large" 
                class="register-btn"
                :loading="loading"
                @click="handleRegister"
            >
              立即注册
            </el-button>
          </el-form-item>
        </el-form>
        <div class="register-footer">
          <a href="javascript:;" @click="goToLogin">已有账号？立即登录</a>
        </div>
      </div>
    </div>
</template>

<script setup>
    import { User, Lock, Avatar, Message, Phone, UserFilled, Upload } from '@element-plus/icons-vue'
    import { ref, reactive } from 'vue'
    import { register } from '@/api/manager'
    import { ElNotification } from 'element-plus'
    import { useRouter } from 'vue-router'

    const router = useRouter()
    const registerForm = ref()
    const loading = ref(false)
    const avatarPreview = ref('') // 头像预览
    const avatarFile = ref(null)  // 头像文件
    
    const form = reactive({
        username: '',
        password: '',
        confirmPassword: '',
        nickname: '',
        email: '',
        phone: '',
        avatar: '' // 头像 base64 或 URL
    })

    // 自定义验证规则：确认密码
    const validateConfirmPassword = (rule, value, callback) => {
        if (value === '') {
            callback(new Error('请再次输入密码'))
        } else if (value !== form.password) {
            callback(new Error('两次输入密码不一致'))
        } else {
            callback()
        }
    }

    // 自定义验证规则：邮箱格式
    const validateEmail = (rule, value, callback) => {
        if (value === '') {
            callback()
        } else {
            const emailReg = /^[a-zA-Z0-9_-]+@[a-zA-Z0-9_-]+(\.[a-zA-Z0-9_-]+)+$/
            if (!emailReg.test(value)) {
                callback(new Error('邮箱格式不正确'))
            } else {
                callback()
            }
        }
    }

    // 自定义验证规则：手机号格式
    const validatePhone = (rule, value, callback) => {
        if (value === '') {
            callback()
        } else {
            const phoneReg = /^1[3-9]\d{9}$/
            if (!phoneReg.test(value)) {
                callback(new Error('手机号格式不正确'))
            } else {
                callback()
            }
        }
    }

    const rules = reactive({
        username: [
            { required: true, message: '用户名不能为空', trigger: 'blur' },
            { min: 3, max: 20, message: '用户名长度在3-20个字符之间', trigger: 'blur' }
        ],
        password: [
            { required: true, message: '密码不能为空', trigger: 'blur' },
            { min: 6, max: 20, message: '密码长度在6-20个字符之间', trigger: 'blur' }
        ],
        confirmPassword: [
            { required: true, message: '确认密码不能为空', trigger: 'blur' },
            { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        nickname: [
            { required: true, message: '昵称不能为空', trigger: 'blur' }
        ],
        email: [
            { validator: validateEmail, trigger: 'blur' }
        ],
        phone: [
            { validator: validatePhone, trigger: 'blur' }
        ]
    })

    // 处理头像上传
    const handleAvatarChange = (file) => {
        console.log('选择的头像文件:', file)
        
        const rawFile = file.raw
        if (!rawFile) return
        
        // 检查文件类型
        const isImage = rawFile.type.startsWith('image/')
        if (!isImage) {
            ElNotification({
                title: '错误',
                message: '请选择图片文件！',
                type: 'error',
                duration: 2000
            })
            return
        }
        
        // 检查文件大小（限制 2MB）
        const isLt2M = rawFile.size / 1024 / 1024 < 2
        if (!isLt2M) {
            ElNotification({
                title: '错误',
                message: '头像大小不能超过 2MB！',
                type: 'error',
                duration: 2000
            })
            return
        }
        
        avatarFile.value = rawFile
        
        // 读取文件并转换为 base64 用于预览
        const reader = new FileReader()
        reader.onload = (e) => {
            avatarPreview.value = e.target.result
            form.avatar = e.target.result // 将 base64 保存到表单
            console.log('头像预览加载成功')
        }
        reader.readAsDataURL(rawFile)
    }

    const handleRegister = () => {
        registerForm.value?.validate((valid) => {
            if (!valid) {
                console.log("表单验证失败")
                ElNotification({
                    title: '提示',
                    message: '请正确填写所有必填项',
                    type: 'warning',
                    duration: 2000,
                    offset: 50
                })
                return false
            }
            
            console.log('表单验证成功，准备注册')
            console.log('注册数据:', {
                username: form.username,
                password: form.password,
                confirmPassword: form.confirmPassword,
                nickname: form.nickname,
                email: form.email,
                phone: form.phone,
                avatar: form.avatar ? '已上传' : '未上传'
            })
            
            loading.value = true
            
            // 准备注册数据
            const registerData = {
                username: form.username,
                password: form.password,
                confirmPassword: form.confirmPassword,
                nickname: form.nickname,
                email: form.email || undefined,
                phone: form.phone || undefined,
                avatar: form.avatar || undefined
            }
            
            register(registerData)
                .then(res => {
                    console.log('注册 API 响应:', res)
                    
                    if (res.data && res.data.success) {
                        ElNotification({
                            title: '成功',
                            message: '注册成功！即将跳转到登录页面',
                            type: 'success',
                            duration: 2000,
                            offset: 50
                        })
                        
                        // 2秒后跳转到登录页面
                        setTimeout(() => {
                            router.push('/login')
                        }, 2000)
                    } else {
                        ElNotification({
                            title: '错误',
                            message: res.data?.message || '注册失败',
                            type: 'error',
                            duration: 3000,
                            offset: 50
                        })
                    }
                })
                .catch(err => {
                    console.error("注册失败:", err)
                    
                    let message = '注册失败，请稍后重试'
                    
                    if (err.response?.data?.message) {
                        message = err.response.data.message
                    } else if (err.response?.status === 400) {
                        message = '请求参数错误，请检查输入'
                    } else if (err.response?.status === 409) {
                        message = '用户名已存在，请使用其他用户名'
                    }
                    
                    ElNotification({
                        title: '错误',
                        message: message,
                        type: 'error',
                        duration: 3000,
                        offset: 50
                    })
                })
                .finally(() => {
                    loading.value = false
                })
        })
    }

    const goToLogin = () => {
        router.push('/login')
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

    /* 页面容器：承载背景图片和注册面板 */
    .register-page {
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
      z-index: 100;
      /* 添加滚动条，防止内容溢出 */
      overflow-y: auto;
    }

    /* 背景遮罩：降低背景亮度，突出注册面板 */
    .register-page::before {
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

    /* 毛玻璃注册面板核心样式 */
    .register-card {
      width: 100%;
      max-width: 420px;
      padding: 40px 30px;
      margin: 20px;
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

    /* 注册面板标题样式 */
    .register-title {
      text-align: center;
      color: #fff;
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 30px;
      letter-spacing: 2px;
    }

    /* 表单项目样式（输入框+标签） */
    .form-item {
      margin-bottom: 20px;
    }

    .form-item label {
      display: block;
      color: #f0f0f0;
      font-size: 14px;
      margin-bottom: 8px;
      letter-spacing: 1px;
    }

    /* el-input组件样式覆盖 */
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
      transition: all 0.3s ease;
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

    /* 错误提示样式 */
    .form-item :deep(.el-form-item__error) {
      color: #ff6b6b !important;
      font-size: 12px;
      background: rgba(0, 0, 0, 0.3);
      padding: 2px 8px;
      border-radius: 4px;
      margin-top: 5px;
    }

    /* 头像上传区域 */
    .avatar-upload-item {
      margin-bottom: 25px;
    }

    .avatar-upload-container {
      display: flex;
      align-items: center;
      gap: 20px;
      padding: 15px;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 8px;
      border: 1px solid rgba(255, 255, 255, 0.1);
    }

    .avatar-preview {
      flex-shrink: 0;
    }

    .preview-avatar {
      background: rgba(255, 255, 255, 0.1);
      border: 2px solid rgba(255, 255, 255, 0.2);
    }

    .avatar-upload-actions {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 8px;
    }

    .avatar-uploader {
      display: inline-block;
    }

    .avatar-uploader :deep(.el-button) {
      background: rgba(64, 158, 255, 0.2) !important;
      border-color: rgba(64, 158, 255, 0.4) !important;
      color: #fff !important;
    }

    .avatar-uploader :deep(.el-button:hover) {
      background: rgba(64, 158, 255, 0.3) !important;
      border-color: rgba(64, 158, 255, 0.6) !important;
    }

    .avatar-hint {
      font-size: 12px;
      color: rgba(255, 255, 255, 0.6);
    }

    /* 注册按钮样式 */
    .register-btn {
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
      margin-top: 10px;
    }

    .register-btn:hover {
      background: #3390e6; /* 按钮 hover 深色 */
      transform: translateY(-2px); /* 轻微上移 */
      box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3); /* 阴影扩散 */
    }

    /* 底部链接样式（跳转登录） */
    .register-footer {
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: 20px;
    }

    .register-footer a {
      color: #f0f0f0;
      font-size: 13px;
      text-decoration: none;
      /* 链接 hover 动画 */
      transition: color 0.3s ease;
    }

    .register-footer a:hover {
      color: #409eff; /* 链接 hover 变色 */
      text-decoration: underline;
    }

    /* 注册面板动画：从下方淡入上移 */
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
      .register-card {
        padding: 30px 20px;
        margin: 10px 20px;
      }

      .register-title {
        font-size: 24px;
      }
    }
</style>
