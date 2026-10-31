import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Legend,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import {
  getDailyComparison,
  getDailySummary,
  getRecommendations,
  getWeeklyComparison,
  getWeeklySummary,
} from '../api/analytics.js';
import PlanVsActualChart from '../components/PlanVsActualChart.jsx';
import GoalProgressCard from '../components/GoalProgressCard.jsx';
import { CATEGORIES } from '../config/resources.js';

const COLORS = ['#4f46e5', '#16a34a', '#f59e0b', '#06b6d4', '#9ca3af'];

function toChartData(timeByCategory) {
  return (timeByCategory ?? []).map((item) => {
    const index = CATEGORIES.findIndex((c) => c.value === item.category);
    return {
      name: index >= 0 ? CATEGORIES[index].label : item.category,
      minutes: item.totalMinutes,
      color: COLORS[index >= 0 ? index : COLORS.length - 1],
    };
  });
}

function todayIso() {
  return new Date().toLocaleDateString('sv-SE');
}

function sumMinutes(data) {
  return data.reduce((sum, d) => sum + d.minutes, 0);
}

export default function HomePage() {
  const [date, setDate] = useState(todayIso);
  const [daily, setDaily] = useState(null);
  const [weekly, setWeekly] = useState(null);
  const [comparisonDaily, setComparisonDaily] = useState(null);
  const [comparisonWeekly, setComparisonWeekly] = useState(null);
  const [scope, setScope] = useState('daily');
  const [recommendations, setRecommendations] = useState([]);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);

    Promise.all([
      getDailySummary(date),
      getWeeklySummary(date),
      getRecommendations(),
      getDailyComparison(date),
      getWeeklyComparison(date),
    ])
      .then(([d, w, r, cd, cw]) => {
        if (cancelled) return;
        setDaily(d);
        setWeekly(w);
        setRecommendations(r ?? []);
        setComparisonDaily(cd);
        setComparisonWeekly(cw);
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
  }, [date]);

  const dailyData = toChartData(daily?.timeByCategory);
  const weeklyData = toChartData(weekly?.timeByCategory);

  return (
    <section>
      <div className="page-head">
        <h1>Pulpit</h1>
        <div className="date-picker">
          <label htmlFor="date">Dzień:</label>
          <input
            id="date"
            type="date"
            value={date}
            onChange={(e) => e.target.value && setDate(e.target.value)}
          />
        </div>
      </div>

      {error && <div className="error">{error}</div>}
      {loading && <p className="muted">Ładowanie...</p>}

      <div className="dashboard-grid">
        <div className="card">
          <h2>Wykonany czas w dniu {date}</h2>
          {dailyData.length === 0 ? (
            <p className="muted">Brak danych dla tego dnia.</p>
          ) : (
            <>
              <p className="muted">Razem: {sumMinutes(dailyData)} min</p>
              <div className="chart-box">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie data={dailyData} dataKey="minutes" nameKey="name" label>
                      {dailyData.map((entry) => (
                        <Cell key={entry.name} fill={entry.color} />
                      ))}
                    </Pie>
                    <Tooltip formatter={(value) => `${value} min`} />
                    <Legend />
                  </PieChart>
                </ResponsiveContainer>
              </div>
            </>
          )}
        </div>

        <div className="card">
          <h2>
            Wykonany czas, tydzień {weekly ? `${weekly.weekStart} – ${weekly.weekEnd}` : ''}
          </h2>
          {weeklyData.length === 0 ? (
            <p className="muted">Brak danych dla tego tygodnia.</p>
          ) : (
            <>
              <p className="muted">Razem: {sumMinutes(weeklyData)} min</p>
              <div className="chart-box">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={weeklyData}>
                    <CartesianGrid strokeDasharray="3 3" />
                    <XAxis dataKey="name" />
                    <YAxis />
                    <Tooltip formatter={(value) => `${value} min`} />
                    <Bar dataKey="minutes" name="Minuty">
                      {weeklyData.map((entry) => (
                        <Cell key={entry.name} fill={entry.color} />
                      ))}
                    </Bar>
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </>
          )}
        </div>
      </div>

      <div className="card">
        <div className="page-head">
          <h2>Plan a wykonanie</h2>
          <div className="toggle">
            <button
              className={scope === 'daily' ? 'btn small' : 'btn small secondary'}
              onClick={() => setScope('daily')}
            >
              Dzień
            </button>
            <button
              className={scope === 'weekly' ? 'btn small' : 'btn small secondary'}
              onClick={() => setScope('weekly')}
            >
              Tydzień
            </button>
          </div>
        </div>
        <PlanVsActualChart comparison={scope === 'daily' ? comparisonDaily : comparisonWeekly} />
      </div>

      <div className="card">
        <h2>Rekomendacje</h2>
              <GoalProgressCard />
        {recommendations.length === 0 ? (
          <p className="muted">Brak rekomendacji.</p>
        ) : (
          <ul className="reco-list">
            {recommendations.map((r, index) => (
              <li key={`${r.type}-${index}`}>
                <span className="tag">{r.type}</span> {r.message}
              </li>
            ))}
          </ul>
        )}
      </div>
    </section>
  );
}