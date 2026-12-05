import { Routes, Route } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext.jsx';
import NavBar from './components/NavBar.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import LoginPage from './pages/LoginPage.jsx';
import AlumniProfilePage from './pages/AlumniProfilePage.jsx';
import AdminPage from './pages/AdminPage.jsx';
import NotFoundPage from './pages/NotFoundPage.jsx';

export default function App() {
  return (
    <AuthProvider>
      <NavBar />
      <Routes>
        <Route path="/" element={<LoginPage />} />
        <Route path="/profile" element={
          <ProtectedRoute role="ALUMNI"><AlumniProfilePage /></ProtectedRoute>
        } />
        <Route path="/admin" element={
          <ProtectedRoute role="ADMIN"><AdminPage /></ProtectedRoute>
        } />
        <Route path="*" element={<NotFoundPage />} />
      </Routes>
    </AuthProvider>
  );
}
