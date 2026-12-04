import { useNavigate } from 'react-router';
import Logo from '../components/Logo.jsx';
import { useAuth } from '../context/AuthContext.jsx';

export default function AppLayout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return (
    <div className="app">
      <header className="app__header">
        <Logo />
        <div className="app__user">
          <span className="tag">{user?.role === 'ADMIN' ? 'admin' : 'student'}</span>
          <span>{user?.fullName}</span>
          <button type="button" className="button button--ghost" onClick={handleLogout}>
            Cerrar sesión
          </button>
        </div>
      </header>
      <main className="app__main">{children}</main>
    </div>
  );
}
