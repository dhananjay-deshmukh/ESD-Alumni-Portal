import { useState } from 'react';
import { apiFetch } from '../api/client.js';

export default function LoginPage() {
  const [statusMsg, setStatusMsg] = useState('');
  const [isError, setIsError] = useState(false);

  async function checkHealth() {
    try {
      const data = await apiFetch('/api/health');
      setStatusMsg(`Backend: ${data.status}`);
      setIsError(false);
    } catch (err) {
      setStatusMsg(err.message);
      setIsError(true);
    }
  }

  return (
    <main>
      <h1>Alumni Portal – Login</h1>
      <p>Google sign-in will be added in the security module.</p>
      <button onClick={checkHealth}>Ping Backend</button>
      {statusMsg && (
        <p className={isError ? 'status error' : 'status'}>{statusMsg}</p>
      )}
    </main>
  );
}
