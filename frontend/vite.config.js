import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/auth': process.env.BACKEND_URL || 'http://localhost:8080',
      '/candidates': process.env.BACKEND_URL || 'http://localhost:8080',
      '/candidate': process.env.BACKEND_URL || 'http://localhost:8080',
    },
  },
})
