import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import 'virtual:windi.css'
import router from './router'


const app = createApp(App)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 将router实例暴露到全局，以便在axios拦截器中使用
window.router = router

app.mount('#app')