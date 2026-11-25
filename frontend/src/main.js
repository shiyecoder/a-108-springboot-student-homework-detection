import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'

// 引入 Element Plus 组件库（全量引入）
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'

// 引入 Element Plus 图标并全局注册
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 引入 NProgress 进度条样式
import 'nprogress/nprogress.css'

// 引入自定义全局样式
import '@/styles/index.scss'

// 创建 Vue 应用实例
const app = createApp(App)

// 全局注册所有 Element Plus 图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 挂载插件
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })

// 挂载应用到 DOM
app.mount('#app')
