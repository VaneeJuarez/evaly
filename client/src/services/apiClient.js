import axios from 'axios';

/**
 * Cliente HTTP único de la aplicación.
 *
 * Autenticación: el JWT viaja en la cookie HttpOnly EVALY_AUTH, que el navegador envía solo.
 * Este código nunca ve ni guarda el JWT (nada en localStorage ni sessionStorage).
 *
 * CSRF: antes de cada POST/PUT/PATCH/DELETE se obtiene un token de GET /auth/csrf y se envía en
 * el encabezado X-XSRF-TOKEN. El token se guarda solo en memoria. Si el backend responde
 * CSRF_INVALID (por ejemplo, tras iniciar o cerrar sesión), se pide uno nuevo y se reintenta una vez.
 */
export const API_BASE = import.meta.env.VITE_API_BASE || '/api';

const api = axios.create({
  baseURL: API_BASE,
  withCredentials: true, // envía las cookies; en la EC2 la API está en el mismo origen
  headers: { 'Content-Type': 'application/json' },
  timeout: 30000,
});

const UNSAFE_METHODS = new Set(['post', 'put', 'patch', 'delete']);

let csrf = null; // { headerName, token }
let csrfRequest = null;

async function getCsrf() {
  if (csrf) return csrf;
  if (!csrfRequest) {
    csrfRequest = api
      .get('/auth/csrf')
      .then((response) => {
        csrf = response.data;
        return csrf;
      })
      .finally(() => {
        csrfRequest = null;
      });
  }
  return csrfRequest;
}

/** Descarta el token CSRF en memoria. El backend invalida su cookie al iniciar y cerrar sesión. */
export function resetCsrf() {
  csrf = null;
}

api.interceptors.request.use(async (config) => {
  if (UNSAFE_METHODS.has(config.method)) {
    const { headerName, token } = await getCsrf();
    config.headers[headerName] = token;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const { config, response } = error;
    if (response?.status === 403 && response.data?.code === 'CSRF_INVALID' && config && !config._csrfRetried) {
      resetCsrf();
      config._csrfRetried = true;
      return api(config);
    }
    return Promise.reject(error);
  },
);

/** Mensaje legible a partir del formato de error del backend ({ code, message, fieldErrors }). */
export function errorMessage(error, fallback = 'Ocurrió un error. Intenta de nuevo.') {
  if (!error?.response) return 'No se pudo conectar con el servidor.';
  return error.response.data?.message || fallback;
}

export function fieldErrors(error) {
  return error?.response?.data?.fieldErrors || {};
}

export default api;
