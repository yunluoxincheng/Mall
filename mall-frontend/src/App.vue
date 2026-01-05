<template>
  <div id="app-container">
    <router-view></router-view>
  </div>
</template>

<script>
  import { useRouter } from 'vue-router'
  import { onMounted } from 'vue'

  export default {
    setup() {
      const router = useRouter()
      
      onMounted(() => {
        // 确保路由正确初始化
        console.log('[App] 应用已加载，当前路由:', router.currentRoute.value.path)
      })
      
      return {
        router
      }
    }
  }
</script>

<style>
#app-container {
  width: 100%;
  height: 100%;
}

/* 确保弹窗显示在最上层 */
.login-notification {
  z-index: 99999 !important;
}
</style>