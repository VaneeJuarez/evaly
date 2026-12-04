import { defineConfig, loadEnv } from 'vite';
import react from '@vitejs/plugin-react';

// VITE_BASE_PATH: ruta pública del frontend.  dev "/", TEST "/front-evaly-test/", PROD "/front-evaly/".
// VITE_API_BASE:  ruta pública de la API.    dev "/api", TEST "/api-evaly-test", PROD "/api-evaly".
// En desarrollo, Vite reenvía /api al backend local: el navegador ve un solo origen (localhost:5173),
// igual que en la EC2 detrás de Nginx, así que las cookies funcionan igual.
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  return {
    base: env.VITE_BASE_PATH || '/',
    plugins: [react()],
    server: {
      port: 5173,
      strictPort: true,
      proxy: {
        '/api': {
          target: env.EVALY_DEV_BACKEND || 'http://localhost:8080',
          changeOrigin: false, // conserva el encabezado Origin del navegador para la validación de origen
        },
      },
    },
    test: {
      environment: 'jsdom',
      globals: true,
    },
  };
});
