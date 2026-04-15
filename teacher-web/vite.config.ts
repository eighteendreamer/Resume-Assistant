import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          vue: ['vue', 'vue-router', 'pinia'],
          naive: ['naive-ui'],
          charts: ['echarts']
        }
      }
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/teacher': 'http://127.0.0.1:8032',
      '/stage': 'http://127.0.0.1:8032'
    }
  }
})
