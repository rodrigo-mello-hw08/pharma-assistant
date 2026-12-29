import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api/catalog': {
        target: 'http://localhost:8080',
        rewrite: path => path.replace(/^\/api\/catalog/, ''),
      },
      '/api/recommendation': {
        target: 'http://localhost:8082',
        rewrite: path => path.replace(/^\/api\/recommendation/, ''),
      },
    },
  },
})
