import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// Vite 构建配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    // 路径别名配置，@ 指向 src 目录
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5185,
    open: true,
    // 代理配置，将 /api 请求转发到后端服务
    proxy: {
      '/api': {
        target: 'http://localhost:8888',
        changeOrigin: true
      }
    }
  }
})
