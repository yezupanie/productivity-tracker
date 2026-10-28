import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { CATEGORIES } from '../config/resources.js';

function formatDifference(value) {
  return value > 0 ? `+${value}` : String(value);
}

export default function PlanVsActualChart({ comparison }) {
  const rows = (comparison?.categories ?? []).map((c) => ({
    name: CATEGORIES.find((x) => x.value === c.category)?.label ?? c.category,
    planned: c.plannedMinutes,
    actual: c.actualMinutes,
    difference: c.differenceMinutes,
  }));

  if (rows.length === 0) {
    return <p className="muted">Brak danych do porównania.</p>;
  }

  return (
    <>
      <p className="muted">
        Okres: {comparison.startDate} – {comparison.endDate}
      </p>
      <div className="chart-box">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={rows}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="name" />
            <YAxis />
            <Tooltip formatter={(value) => `${value} min`} />
            <Legend />
            <Bar dataKey="planned" name="Plan" fill="#9ca3af" />
            <Bar dataKey="actual" name="Wykonanie" fill="#4f46e5" />
          </BarChart>
        </ResponsiveContainer>
      </div>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Kategoria</th>
              <th>Plan (min)</th>
              <th>Wykonanie (min)</th>
              <th>Różnica (min)</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.name}>
                <td>{r.name}</td>
                <td>{r.planned}</td>
                <td>{r.actual}</td>
                <td>{formatDifference(r.difference)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}