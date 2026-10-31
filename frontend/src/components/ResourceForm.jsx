import { useState } from 'react';

function toFormValues(fields, item) {
  const values = {};
  for (const f of fields) {
    const v = item?.[f.name];
    if (v === null || v === undefined) values[f.name] = '';
    else if (f.type === 'time') values[f.name] = String(v).slice(0, 5);
    else values[f.name] = v;
  }
  return values;
}

function toPayload(fields, values) {
  const payload = {};
  for (const f of fields) {
    const v = values[f.name];
    if (v === '' || v === undefined) payload[f.name] = null;
    else if (f.type === 'number' || f.type === 'relation') payload[f.name] = Number(v);
    else payload[f.name] = v;
  }
  return payload;
}

function fieldErrors(body) {
  if (!body || typeof body !== 'object') return [];
  if (typeof body.message === 'string' || typeof body.error === 'string') return [];
  const entries = Object.entries(body);
  return entries.length > 0 && entries.every(([, v]) => typeof v === 'string') ? entries : [];
}

function ErrorBox({ error, fields }) {
  const entries = fieldErrors(error.body);

  if (entries.length === 0) {
    return <div className="error">{error.message}</div>;
  }

  return (
    <div className="error">
      Popraw dane w formularzu:
      <ul>
        {entries.map(([name, message]) => (
          <li key={name}>
            {fields.find((f) => f.name === name)?.label ?? name}: {message}
          </li>
        ))}
      </ul>
    </div>
  );
}

function Field({ field, value, onChange, relationItems }) {
  const common = {
    id: field.name,
    value,
    required: field.required,
    onChange: (e) => onChange(field.name, e.target.value),
  };

  let input;
  if (field.type === 'textarea') {
    input = <textarea rows={3} {...common} />;
  } else if (field.type === 'select') {
    input = (
      <select {...common}>
        <option value="">— wybierz —</option>
        {field.options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
      </select>
    );
  } else if (field.type === 'relation') {
    input = (
      <select {...common}>
        <option value="">— brak —</option>
        {relationItems.map((r) => <option key={r.id} value={r.id}>{r[field.labelKey]}</option>)}
      </select>
    );
  } else {
    input = <input type={field.type} min={field.min} {...common} />;
  }

  return (
    <div className="field">
      <label htmlFor={field.name}>{field.label}{field.required ? ' *' : ''}</label>
      {input}
    </div>
  );
}

export default function ResourceForm({ config, initial, relations, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => toFormValues(config.fields, initial));
  const [error, setError] = useState(null);
  const [saving, setSaving] = useState(false);

  const handleChange = (name, value) => setValues((prev) => ({ ...prev, [name]: value }));

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    setSaving(true);
    try {
      await onSubmit(toPayload(config.fields, values));
    } catch (err) {
      setError(err);
      setSaving(false);
    }
  }

  return (
    <form className="card" onSubmit={handleSubmit}>
      <h2>{initial?.id ? 'Edycja' : 'Nowy element'}</h2>
      {error && <ErrorBox error={error} fields={config.fields} />}
      {config.fields.map((f) => (
        <Field
          key={f.name}
          field={f}
          value={values[f.name]}
          onChange={handleChange}
          relationItems={relations[f.name] ?? []}
        />
      ))}
      <div className="form-actions">
        <button className="btn" disabled={saving}>{saving ? 'Zapisywanie...' : 'Zapisz'}</button>
        <button type="button" className="btn secondary" onClick={onCancel}>Anuluj</button>
      </div>
    </form>
  );
}