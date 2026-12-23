import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// En développement, /api est redirigé vers l'API Gateway (port 8888)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8888'
    }
  }
})
