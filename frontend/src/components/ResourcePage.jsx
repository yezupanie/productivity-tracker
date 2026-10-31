import { useCallback, useEffect, useMemo, useState } from 'react';
import { apiRequest } from '../api/apiClient.js';
import { createCrud } from '../api/crud.js';
import ResourceForm from './ResourceForm.jsx';

function isEmpty(value) {
  return value === null || value === undefined || value === '';
}

function sortItems(items, sort) {
  if (!sort) return items;
  const keys = Array.isArray(sort.by) ? sort.by : [sort.by];
  const factor = sort.direction === 'desc' ? -1 : 1;

  return [...items].sort((x, y) => {
    for (const key of keys) {
      const xv = x[key];
      const yv = y[key];
      if (isEmpty(xv) !== isEmpty(yv)) return isEmpty(xv) ? 1 : -1;
      if (isEmpty(xv)) continue;
      const result = typeof xv === 'number' && typeof yv === 'number'
        ? xv - yv
        : String(xv).localeCompare(String(yv));
      if (result !== 0) return result * factor;
    }
    return 0;
  });
}

function renderCell(item, field, relations) {
  const v = item[field.name];
  if (isEmpty(v)) return '—';
  if (field.type === 'relation') {
    const rel = relations[field.name]?.find((r) => r.id === v);
    return rel ? rel[field.labelKey] : v;
  }
  if (field.type === 'select') return field.options.find((o) => o.value === v)?.label ?? v;
  if (field.type === 'time') return String(v).slice(0, 5);
  return v;
}

export default function ResourcePage({ config }) {
  const crud = useMemo(() => createCrud(config.path), [config.path]);
  const [items, setItems] = useState([]);
  const [relations, setRelations] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [editing, setEditing] = useState(null);

  const load = useCallback(async () => {
    setError(null);
    try {
      setItems(await crud.list());
      const rel = {};
      for (const f of config.fields.filter((x) => x.type === 'relation')) {
        rel[f.name] = await apiRequest(f.source);
      }
      setRelations(rel);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [crud, config.fields]);

  useEffect(() => {
    load();
  }, [load]);

  const sortedItems = useMemo(() => sortItems(items, config.sort), [items, config.sort]);

  async function handleSubmit(payload) {
    if (editing?.id) await crud.update(editing.id, payload);
    else await crud.create(payload);
    setEditing(null);
    await load();
  }

  async function handleDelete(item) {
    if (!window.confirm('Usunąć ten element?')) return;
    try {
      await crud.remove(item.id);
      await load();
    } catch (err) {
      setError(err.message);
    }
  }

  const columns = config.fields.filter((f) => f.list !== false);

  return (
    <section>
      <div className="page-head">
        <h1>{config.title}</h1>
        {!editing && <button className="btn" onClick={() => setEditing({})}>+ Dodaj</button>}
      </div>

      {error && <div className="error">{error}</div>}

      {editing && (
        <ResourceForm
          key={editing.id ?? 'new'}
          config={config}
          initial={editing}
          relations={relations}
          onSubmit={handleSubmit}
          onCancel={() => setEditing(null)}
        />
      )}

      {loading ? (
        <p className="muted">Ładowanie...</p>
      ) : sortedItems.length === 0 ? (
        <p className="muted">Brak danych. Dodaj pierwszy element.</p>
      ) : (
        <div className="table-wrap card">
          <table>
            <thead>
              <tr>
                {columns.map((c) => <th key={c.name}>{c.label}</th>)}
                <th />
              </tr>
            </thead>
            <tbody>
              {sortedItems.map((item) => (
                <tr key={item.id}>
                  {columns.map((c) => <td key={c.name}>{renderCell(item, c, relations)}</td>)}
                  <td className="actions">
                    <button className="btn secondary small" onClick={() => setEditing(item)}>Edytuj</button>
                    <button className="btn danger small" onClick={() => handleDelete(item)}>Usuń</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}