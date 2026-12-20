import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// All API calls go to the API Gateway (port 8083).
// The dev server forwards them, so the browser only ever talks to
// localhost:5173 and there are no CORS problems during development.
const GATEWAY = 'http://localhost:8083'

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/expenses': { target: GATEWAY, changeOrigin: true },
      '/api': { target: GATEWAY, changeOrigin: true },
    },
  },
})
