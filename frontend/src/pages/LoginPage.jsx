import { useEffect, useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { GoogleLogin } from '@react-oauth/google';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const { user, loading, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [error, setError] = useState('');
  const expired = new URLSearchParams(location.search).get('expired') === '1';

  useEffect(() => {
    if (!loading && user) {
      navigate(user.role === 'ADMIN' ? '/admin' : '/profile', { replace: true });
    }
  }, [user, loading, navigate]);

  async function handleSuccess(cred) {
    setError('');
    try {
      await login(cred.credential);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main>
      <h1>Alumni Portal – Login</h1>
      {expired && (
        <p className="status error">Your session has expired, please log in again.</p>
      )}
      <GoogleLogin
        onSuccess={handleSuccess}
        onError={() => setError('Google sign-in failed.')}
      />
      {error && <p className="status error">{error}</p>}
    </main>
  );
}
