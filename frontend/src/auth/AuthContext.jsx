import { createContext, useContext, useEffect, useState } from 'react';
import { googleLogout } from '@react-oauth/google';
import { apiFetch } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(!!sessionStorage.getItem('token'));

  // Restore session on first mount if a token is stored
  useEffect(() => {
    const token = sessionStorage.getItem('token');
    if (!token) return;
    apiFetch('/api/auth/me')
      .then(data => { setUser(data); setLoading(false); })
      .catch(() => {
        sessionStorage.removeItem('token');
        setLoading(false);
      });
  }, []);

  async function login(credential) {
    sessionStorage.setItem('token', credential);
    const data = await apiFetch('/api/auth/me');
    if (!data.role) {
      sessionStorage.removeItem('token');
      throw new Error('This Google account is not registered as an alumnus or admin.');
    }
    setUser(data);
  }

  function logout() {
    googleLogout();
    sessionStorage.removeItem('token');
    setUser(null);
  }

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
