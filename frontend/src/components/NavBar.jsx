import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

// Top navigation bar: brand, home link (role-aware), user name + role badge, logout button.
export default function NavBar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/');
  }

  return (
    <nav>
      <span className="nav-brand">Alumni Portal</span>
      {user ? (
        <>
          <Link to={user.role === 'ADMIN' ? '/admin' : '/profile'}>Home</Link>
          <div className="nav-right">
            <span className="nav-username">{user.name}</span>
            <span className="role-badge">{user.role}</span>
            <button className="btn btn--sm" onClick={handleLogout}>Logout</button>
          </div>
        </>
      ) : (
        <Link to="/">Login</Link>
      )}
    </nav>
  );
}
