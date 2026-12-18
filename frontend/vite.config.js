import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 前端开发服务器；/api 和 /uploads 代理到本地 Spring Boot。
export default defineConfig({
  plugins: [vue()],
  server: {
    host: '0.0.0.0',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
