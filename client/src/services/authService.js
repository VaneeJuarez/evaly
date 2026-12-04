import api, { resetCsrf } from './apiClient.js';

// Ninguna de estas respuestas contiene el JWT: el backend lo entrega solo en la cookie HttpOnly.

export async function register({ fullName, email, password }) {
  const { data } = await api.post('/auth/register', { fullName, email, password });
  resetCsrf();
  return data;
}

export async function login({ email, password }) {
  const { data } = await api.post('/auth/login', { email, password });
  resetCsrf();
  return data;
}

export async function logout() {
  try {
    await api.post('/auth/logout');
  } finally {
    resetCsrf();
  }
}

/** Usuario de la sesión actual, o null si no hay sesión válida. */
export async function currentUser() {
  try {
    const { data } = await api.get('/auth/me');
    return data;
  } catch (error) {
    if (error.response?.status === 401) return null;
    throw error;
  }
}
