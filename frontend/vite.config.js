import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig(({ mode }) => ({
  base: mode === 'production' ? '/paw-2025a-07/' : '/',
  plugins: [react()],
  test: {
    environment: 'jsdom',

    globals: true,
    setupFiles: ['./src/__tests__/setup/setup.js'],

    env: {
      VITE_API_BASE: 'http://localhost:8080/paw-2025a-07',
    },
  },
}))
