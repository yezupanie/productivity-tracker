import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const links = [
  { to: '/', label: 'Pulpit', end: true },
  { to: '/tasks', label: 'Zadania' },
  { to: '/goals', label: 'Cele' },
  { to: '/time-blocks', label: 'Bloki czasowe' },
  { to: '/activity-logs', label: 'Aktywności' },
];

export default function Layout() {
   const { logout } = useAuth();
   return (
    <>
      <header className="topbar">
        <strong className="brand">Productivity Tracker</strong>

        <nav className="nav">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} end={link.end}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        <button className="btn secondary small" onClick={logout}>
          Wyloguj
        </button>
      </header>

      <main className="container">
        <Outlet />
      </main>
    </>
  );
}