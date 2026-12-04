import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router';
import AuthLayout from '../../layouts/AuthLayout.jsx';
import TextField from '../../components/TextField.jsx';
import { useAuth } from '../../context/AuthContext.jsx';
import { homeFor } from '../../routes/ProtectedRoute.jsx';
import { errorMessage, fieldErrors } from '../../services/apiClient.js';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/** Validación en el navegador; el backend repite todas las validaciones. */
export function validateRegistration({ fullName, email, password, confirm }) {
  const errors = {};
  if (!fullName.trim()) errors.fullName = 'El nombre es obligatorio.';
  else if (fullName.trim().length > 120) errors.fullName = 'El nombre admite hasta 120 caracteres.';
  if (!EMAIL_PATTERN.test(email.trim())) errors.email = 'El correo no es válido.';
  if (password.length < 8 || password.length > 72) errors.password = 'La contraseña debe tener entre 8 y 72 caracteres.';
  if (confirm !== password) errors.confirm = 'Las contraseñas no coinciden.';
  return errors;
}

export default function RegisterPage() {
  const { user, loading, register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirm: '' });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!loading && user) return <Navigate to={homeFor(user)} replace />;

  const update = (event) => setForm({ ...form, [event.target.name]: event.target.value });

  async function handleSubmit(event) {
    event.preventDefault();
    const found = validateRegistration(form);
    setErrors(found);
    setError('');
    if (Object.keys(found).length > 0) return;
    setSubmitting(true);
    try {
      const created = await register({ fullName: form.fullName.trim(), email: form.email.trim(), password: form.password });
      navigate(homeFor(created), { replace: true });
    } catch (err) {
      setErrors(fieldErrors(err));
      setError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <AuthLayout title="Crea tu cuenta" subtitle="Aprender con intención. Avanzar a tu propio ritmo.">
      <form className="form" onSubmit={handleSubmit} noValidate>
        <TextField label="Nombre completo" name="fullName" autoComplete="name" value={form.fullName} onChange={update} error={errors.fullName} />
        <TextField label="Correo" name="email" type="email" autoComplete="email" value={form.email} onChange={update} error={errors.email} />
        <TextField
          label="Contraseña"
          name="password"
          type="password"
          autoComplete="new-password"
          value={form.password}
          onChange={update}
          error={errors.password}
        />
        <TextField
          label="Confirma la contraseña"
          name="confirm"
          type="password"
          autoComplete="new-password"
          value={form.confirm}
          onChange={update}
          error={errors.confirm}
        />
        {error && (
          <p className="alert" role="alert">
            {error}
          </p>
        )}
        <button type="submit" className="button" disabled={submitting}>
          {submitting ? 'Creando cuenta…' : 'Crear cuenta'}
        </button>
      </form>
      <p className="auth__switch">
        ¿Ya tienes cuenta? <Link to="/login">Inicia sesión</Link>
      </p>
    </AuthLayout>
  );
}
