import { afterEach, describe, expect, it } from 'vitest';
import api, { resetCsrf } from './apiClient.js';

/** Adaptador falso de Axios: registra las solicitudes y responde según la URL. */
function fakeAdapter(handler) {
  const calls = [];
  api.defaults.adapter = async (config) => {
    calls.push({ method: config.method, url: config.url, headers: { ...config.headers } });
    const { status = 200, data = {} } = handler(config, calls.length) || {};
    const response = { data, status, statusText: '', headers: {}, config, request: {} };
    if (status >= 400) {
      const error = new Error(`HTTP ${status}`);
      error.config = config;
      error.response = response;
      throw error;
    }
    return response;
  };
  return calls;
}

afterEach(() => {
  resetCsrf();
});

describe('apiClient', () => {
  it('envía cookies y no agrega encabezado Authorization', async () => {
    const calls = fakeAdapter(() => ({ data: {} }));
    await api.get('/auth/me');
    expect(api.defaults.withCredentials).toBe(true);
    expect(calls[0].headers.Authorization).toBeUndefined();
  });

  it('obtiene el token CSRF y lo envía en las solicitudes POST', async () => {
    const calls = fakeAdapter((config) =>
      config.url === '/auth/csrf' ? { data: { headerName: 'X-XSRF-TOKEN', token: 'abc' } } : { data: {} },
    );
    await api.post('/auth/login', {});
    expect(calls.map((c) => c.url)).toEqual(['/auth/csrf', '/auth/login']);
    expect(calls[1].headers['X-XSRF-TOKEN']).toBe('abc');
  });

  it('no pide token CSRF para solicitudes GET', async () => {
    const calls = fakeAdapter(() => ({ data: {} }));
    await api.get('/auth/me');
    expect(calls.map((c) => c.url)).toEqual(['/auth/me']);
  });

  it('renueva el token y reintenta una vez si el backend responde CSRF_INVALID', async () => {
    let tokenNumber = 0;
    const calls = fakeAdapter((config, n) => {
      if (config.url === '/auth/csrf') {
        tokenNumber += 1;
        return { data: { headerName: 'X-XSRF-TOKEN', token: `t${tokenNumber}` } };
      }
      return n === 2 ? { status: 403, data: { code: 'CSRF_INVALID' } } : { data: { ok: true } };
    });
    const response = await api.post('/auth/logout');
    expect(response.data.ok).toBe(true);
    expect(calls.map((c) => c.url)).toEqual(['/auth/csrf', '/auth/logout', '/auth/csrf', '/auth/logout']);
    expect(calls[3].headers['X-XSRF-TOKEN']).toBe('t2');
  });
});
