import { Link } from 'react-router-dom';

// Shown for any URL that doesn't match a defined route.
export default function NotFoundPage() {
  return (
    <main>
      <h1>404 – Page Not Found</h1>
      <p>The page you are looking for does not exist.</p>
      <p style={{ marginTop: '1rem' }}>
        <Link to="/">Go to home</Link>
      </p>
    </main>
  );
}
