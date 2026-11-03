import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { resolve } from 'path'

// 本地联调时后端地址，可通过 VITE_PROXY_TARGET 覆盖（默认 8001）
const apiTarget = process.env.VITE_PROXY_TARGET || 'http://localhost:8001'

export default defineConfig({
  // 前端静态资源统一挂在 /rental-house 上下文根下
  base: '/rental-house/',
  plugins: [
    vue(),
    AutoImport({ resolvers: [ElementPlusResolver()] }),
    Components({ resolvers: [ElementPlusResolver()] })
  ],
  resolve: {
    alias: { '@': resolve(__dirname, 'src') }
  },
  server: {
    port: 5173,
    proxy: {
      // 接口与静态资源共用 /rental-house 上下文根：
      // axios 请求统一携带 Accept: application/json，页面与静态资源请求则交给 Vite 处理
      '/rental-house': {
        target: apiTarget,
        changeOrigin: true,
        bypass(req) {
          const accept = String(req.headers.accept || '')
          // 非接口请求跳过后端代理，继续交给 Vite 处理静态资源与 SPA 路由
          if (!accept.includes('application/json')) return req.url
        }
      }
    }
  }
})
