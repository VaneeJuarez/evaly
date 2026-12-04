/** Logotipo evaly.: nombre en serif con avioncito de papel y trayectoria discontinua. */
export default function Logo({ size = 'md' }) {
  return (
    <span className={`logo logo--${size}`} aria-label="evaly.">
      <svg className="logo__trail" viewBox="0 0 120 40" aria-hidden="true">
        <path d="M2 34 C 30 40, 60 30, 92 12" fill="none" stroke="currentColor" strokeWidth="1.2" strokeDasharray="3 4" />
        <path d="M92 12 L116 4 L104 20 L100 14 Z M100 14 L116 4" fill="none" stroke="currentColor" strokeWidth="1.2" strokeLinejoin="round" />
      </svg>
      <span className="logo__text">evaly.</span>
    </span>
  );
}
