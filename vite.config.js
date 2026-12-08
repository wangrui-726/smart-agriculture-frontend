import { fileURLToPath, URL } from 'node:url'
import os from 'node:os'
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { viteMockServe } from 'vite-plugin-mock'

// 取本机局域网 IPv4，供溯源二维码在 localhost 访问时替换，保证手机扫码可达
const VIRTUAL_IFACE = /(vmware|virtualbox|vethernet|hyper-v|wsl|docker|tailscale|zerotier|loopback|radmin|tap|tun)/i

function getLanIp() {
  const nets = os.networkInterfaces()
  const candidates = []
  for (const name of Object.keys(nets)) {
    if (VIRTUAL_IFACE.test(name)) continue
    for (const net of nets[name] || []) {
      // 排除虚拟网卡常用的网关型地址（如 VMware 的 x.x.x.1）
      if (net.family === 'IPv4' && !net.internal && !net.address.endsWith('.1')) {
        candidates.push(net.address)
      }
    }
  }
  return (
    candidates.find((ip) => ip.startsWith('192.168.')) ||
    candidates.find((ip) => ip.startsWith('10.')) ||
    candidates.find((ip) => /^172\.(1[6-9]|2\d|3[01])\./.test(ip)) ||
    candidates[0] ||
    ''
  )
}

export default defineConfig(({ mode }) => {
  // 默认连接真实后端；执行 npm run dev:mock 时加载 .env.mock 恢复 Mock
  const env = loadEnv(mode, process.cwd(), '')
  const useRealApi = env.VITE_USE_REAL_API !== 'false'

  return {
  plugins: [
    // 将局域网 IP 注入 index.html，供溯源二维码在 localhost 调试时替换为可能被手机访问的地址
    {
      name: 'inject-lan-ip',
      transformIndexHtml(html) {
        const lanIp = getLanIp()
        if (!lanIp) return html
        return html.replace('<head>', `<head>\n    <meta name="lan-ip" content="${lanIp}" />`)
      }
    },
    vue(),
    viteMockServe({
      mockPath: 'mock',
      enable: !useRealApi,
      logger: false
    })
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: useRealApi
      ? {
          '/api': {
            target: 'http://localhost:8080',
            changeOrigin: true
          }
        }
      : undefined
  },
  build: {
    chunkSizeWarningLimit: 1800,
    rollupOptions: {
      output: {
        manualChunks(id) {
          if (!id.includes('node_modules')) return
          if (id.includes('echarts') || id.includes('zrender')) return 'vendor-echarts'
          if (id.includes('element-plus') || id.includes('@element-plus')) return 'vendor-element'
          if (id.includes('vant')) return 'vendor-vant'
          if (id.includes('vue-router') || id.includes('pinia') || id.includes('vue/dist')) return 'vendor-vue'
        }
      }
    }
  }
  }
})
