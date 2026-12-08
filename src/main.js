import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import Vant from 'vant'
import 'element-plus/dist/index.css'
import 'vant/lib/index.css'
import 'nprogress/nprogress.css'

import App from './App.vue'
import router from './router'
import pinia from './stores'
import permissionDirective from './directives/permission'
import './router/guard'

import '@/assets/styles/variables.css'
import '@/assets/styles/global.css'
import '@/assets/styles/element-theme.css'

async function bootstrap() {
  // 仅显式开启 Mock 构建时才注入生产 Mock，默认使用真实后端
  if (import.meta.env.PROD && import.meta.env.VITE_USE_MOCK === 'true') {
    const { setupProdMockServer } = await import('../mock/_createProductionServer')
    await setupProdMockServer()
  }

  const app = createApp(App)
  app.use(pinia)
  app.use(router)
  app.use(ElementPlus, { locale: zhCn })
  app.use(Vant)
  app.use(permissionDirective)

  Object.entries(ElementPlusIcons).forEach(([name, component]) => {
    app.component(name, component)
  })

  app.mount('#app')
}

bootstrap()
