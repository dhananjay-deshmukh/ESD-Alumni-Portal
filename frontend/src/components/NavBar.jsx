import { Link } from 'react-router-dom';

export default function NavBar() {
  return (
    <nav>
      <span style={{ fontWeight: 700, marginRight: '1rem' }}>Alumni Portal</span>
      <Link to="/">Home</Link>
      <Link to="/profile">My Profile</Link>
      <Link to="/admin">Admin</Link>
    </nav>
  );
}
