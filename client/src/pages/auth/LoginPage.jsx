import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router';
import AuthLayout from '../../layouts/AuthLayout.jsx';
import TextField from '../../components/TextField.jsx';
import { useAuth } from '../../context/AuthContext.jsx';
import { homeFor } from '../../routes/ProtectedRoute.jsx';
import { errorMessage } from '../../services/apiClient.js';

export default function LoginPage() {
  const { user, loading, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ email: '', password: '' });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (!loading && user) return <Navigate to={homeFor(user)} replace />;

  const update = (event) => setForm({ ...form, [event.target.name]: event.target.value });

  async function handleSubmit(event) {
    event.preventDefault();
    if (!form.email.trim() || !form.password) {
      setError('Escribe tu correo y tu contraseña.');
      return;
    }
    setError('');
    setSubmitting(true);
    try {
      const loggedIn = await login({ email: form.email.trim(), password: form.password });
      navigate(location.state?.from || homeFor(loggedIn), { replace: true });
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <AuthLayout title="Inicia sesión" subtitle="Practica y descubre el nivel de cada habilidad.">
      <form className="form" onSubmit={handleSubmit} noValidate>
        <TextField label="Correo" name="email" type="email" autoComplete="email" value={form.email} onChange={update} />
        <TextField
          label="Contraseña"
          name="password"
          type="password"
          autoComplete="current-password"
          value={form.password}
          onChange={update}
        />
        {error && (
          <p className="alert" role="alert">
            {error}
          </p>
        )}
        <button type="submit" className="button" disabled={submitting}>
          {submitting ? 'Entrando…' : 'Entrar'}
        </button>
      </form>
      <p className="auth__switch">
        ¿No tienes cuenta? <Link to="/register">Regístrate</Link>
      </p>
    </AuthLayout>
  );
}
