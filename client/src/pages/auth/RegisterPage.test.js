import { describe, expect, it } from 'vitest';
import { validateRegistration } from './RegisterPage.jsx';

describe('validateRegistration', () => {
  const valid = { fullName: 'Ana', email: 'ana@evaly.local', password: 'password-123', confirm: 'password-123' };

  it('acepta datos válidos', () => {
    expect(validateRegistration(valid)).toEqual({});
  });

  it('rechaza campos vacíos, correo inválido, contraseña corta y confirmación distinta', () => {
    const errors = validateRegistration({ fullName: ' ', email: 'no-es-correo', password: 'corta', confirm: 'otra' });
    expect(Object.keys(errors).sort()).toEqual(['confirm', 'email', 'fullName', 'password']);
  });
});
