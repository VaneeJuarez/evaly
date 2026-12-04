import AppLayout from '../../layouts/AppLayout.jsx';
import { useAuth } from '../../context/AuthContext.jsx';

export default function DashboardPage() {
  const { user } = useAuth();
  return (
    <AppLayout>
      <h1 className="page-title">Hola, {user.fullName.split(' ')[0]}</h1>
      <p className="muted">La selección de nivel y los exámenes llegarán en el siguiente módulo.</p>
    </AppLayout>
  );
}
