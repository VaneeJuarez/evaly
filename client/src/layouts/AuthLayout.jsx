import Logo from '../components/Logo.jsx';

export default function AuthLayout({ title, subtitle, children }) {
  return (
    <main className="auth">
      <section className="auth__card">
        <Logo size="lg" />
        <h1 className="auth__title">{title}</h1>
        {subtitle && <p className="auth__subtitle">{subtitle}</p>}
        {children}
      </section>
      <p className="disclaimer">
        Herramienta de práctica académica. No es un examen oficial de TOEFL ni está afiliada a ETS.
      </p>
    </main>
  );
}
