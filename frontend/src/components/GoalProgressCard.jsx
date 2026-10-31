import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { getGoalProgress } from '../api/analytics.js';

const GOAL_TYPE_LABELS = {
  SHORT_TERM: 'Krótkoterminowy',
  LONG_TERM: 'Długoterminowy',
};

export default function GoalProgressCard() {
  const [goals, setGoals] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    getGoalProgress()
      .then((data) => {
        if (!cancelled) setGoals(data ?? []);
      })
      .catch((err) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoading(false);
      });
    return () => {
      cancelled = true;
    };
  }, []);

  return (
    <div className="card">
      <h2>Realizacja celów</h2>
      {error && <div className="error">{error}</div>}
      {loading && <p className="muted">Ładowanie...</p>}

      {!loading && !error && goals.length === 0 && (
        <p className="muted">Brak celów. Dodaj cel w zakładce Cele.</p>
      )}

      {goals.length > 0 && (
        <>
          <p className="muted">
            Czas liczony z aktywności przypisanych do zadań danego celu. Aby aktywność się
            liczyła, wybierz w niej pole „Zadanie”.
          </p>
          <div style={{ height: Math.max(180, goals.length * 50) }}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={goals} layout="vertical">
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis type="number" />
                <YAxis type="category" dataKey="title" width={140} />
                <Tooltip formatter={(value) => `${value} min`} />
                <Bar dataKey="totalMinutes" name="Wykonany czas" fill="#4f46e5" />
              </BarChart>
            </ResponsiveContainer>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Cel</th>
                  <th>Typ</th>
                  <th>Metryka</th>
                  <th>Termin</th>
                  <th>Zadania</th>
                  <th>Aktywności</th>
                  <th>Czas (min)</th>
                </tr>
              </thead>
              <tbody>
                {goals.map((g) => (
                  <tr key={g.goalId}>
                    <td>{g.title}</td>
                    <td>{GOAL_TYPE_LABELS[g.type] ?? g.type}</td>
                    <td>{g.targetMetric ?? '—'}</td>
                    <td>{g.deadline ?? '—'}</td>
                    <td>{g.taskCount}</td>
                    <td>{g.activityCount}</td>
                    <td>{g.totalMinutes}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}