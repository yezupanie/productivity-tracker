import { useEffect, useState } from 'react';
import { apiRequest } from '../api/apiClient.js';

export default function HomePage() {
  const [status, setStatus] = useState('sprawdzanie...');

  useEffect(() => {
    apiRequest('/actuator/health')
      .then((data) => setStatus(data.status))
      .catch((error) => setStatus(`błąd: ${error.message}`));
  }, []);

  return (
    <section>
      <h1>Pulpit</h1>
      <p>
        Status backendu: <strong>{status}</strong>
      </p>
    </section>
  );
}