import { Navigate, Outlet, useLocation } from 'react-router';
import { useAuth } from '../context/AuthContext.jsx';

export function homeFor(user) {
  return user?.role === 'ADMIN' ? '/admin' : '/dashboard';
}

/**
 * Protege rutas por sesión y rol. Es solo una ayuda de navegación:
 * la autorización real la aplica el backend en cada endpoint.
 */
export default function ProtectedRoute({ roles }) {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return <p className="page-status">Cargando…</p>;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (roles && !roles.includes(user.role)) return <Navigate to={homeFor(user)} replace />;
  return <Outlet />;
}
