import { Navigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function ProtectedRoute({ role, children }) {
  const { user, loading } = useAuth();

  if (loading) return <main><p>Loading…</p></main>;
  if (!user) return <Navigate to="/" replace />;
  if (role && user.role !== role) {
    return (
      <main>
        <h1>Not Authorised</h1>
        <p>You do not have permission to view this page.</p>
      </main>
    );
  }
  return children;
}
