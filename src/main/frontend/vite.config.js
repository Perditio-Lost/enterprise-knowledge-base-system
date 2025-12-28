import { fileURLToPath, URL } from 'node:url'
import path from 'node:path'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  build: {
    // 关键：输出到 Spring Boot 的 static 目录
    outDir: path.resolve(
        fileURLToPath(new URL('.', import.meta.url)),
        '../resources/static'
    ),
    
    // 每次构建前清空 static（确保旧资源不会残留）
    emptyOutDir: true,
  },
  // 必须显式指定
  base: '/',
})
