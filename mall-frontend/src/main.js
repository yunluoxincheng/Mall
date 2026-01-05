import './assets/main.css'

import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'virtual:windi.css'
import router from './router'


const app = createApp(App)
app.use(router)
app.use(ElementPlus)

// 将router实例暴露到全局，以便在axios拦截器中使用
window.router = router

app.mount('#app')