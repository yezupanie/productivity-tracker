import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="card auth-card">
      <h1>Nie znaleziono strony</h1>
      <p className="muted">Podany adres nie istnieje.</p>
      <Link to="/">Wróć na pulpit</Link>
    </div>
  );
}