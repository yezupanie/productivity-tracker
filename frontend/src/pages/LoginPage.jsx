import { useEffect, useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

export default function LoginPage() {
  const { login, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);
       const [info] = useState(() => {
         try {
           return sessionStorage.getItem('pt_session_expired')
             ? 'Sesja wygasła. Zaloguj się ponownie.'
             : null;
         } catch {
           return null;
         }
       });

       useEffect(() => {
         try {
           sessionStorage.removeItem('pt_session_expired');
         } catch {
           // pomijamy
         }
       }, []);

  if (isAuthenticated) return <Navigate to="/" replace />;

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await login(username, password);
      navigate(location.state?.from?.pathname ?? '/', { replace: true });
    } catch (err) {
      setError(err.status === 401 || err.status === 403
        ? 'Nieprawidłowa nazwa użytkownika lub hasło.'
        : err.message);
      setLoading(false);
    }
  }

  return (
    <div className="card auth-card">
      <h1>Logowanie</h1>
      {info && <div className="info">{info}</div>}
      {error && <div className="error">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="field">
          <label htmlFor="username">Nazwa użytkownika</label>
          <input id="username" value={username} onChange={(e) => setUsername(e.target.value)} required autoFocus />
        </div>
        <div className="field">
          <label htmlFor="password">Hasło</label>
          <input id="password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        </div>
        <button className="btn" disabled={loading}>{loading ? 'Logowanie...' : 'Zaloguj'}</button>
      </form>
      <p className="muted">Nie masz konta? <Link to="/register">Zarejestruj się</Link></p>
    </div>
  );
}