import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// The frontend calls the API Gateway directly at VITE_API_BASE_URL.
// The gateway's CORS settings allow this origin (http://localhost:5173).
export default defineConfig({
  plugins: [react()],
  server: { port: 5173 },
})