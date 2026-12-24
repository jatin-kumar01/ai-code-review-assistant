import { createContext, useContext, useState } from 'react';
import api from '../services/api.js';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('token'));
  const [email, setEmail] = useState(() => localStorage.getItem('userEmail') || '');

  const login = async (userEmail, password) => {
    const { data } = await api.post('/auth/login', { email: userEmail, password });
    localStorage.setItem('token', data.token);
    localStorage.setItem('userEmail', userEmail);
    setToken(data.token);
    setEmail(userEmail);
  };

  const register = async (fullName, userEmail, password) => {
    const { data } = await api.post('/auth/register', {
      fullName,
      email: userEmail,
      password,
    });
    localStorage.setItem('token', data.token);
    localStorage.setItem('userEmail', userEmail);
    setToken(data.token);
    setEmail(userEmail);
  };

  const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userEmail');
    setToken(null);
    setEmail('');
  };

  return (
    <AuthContext.Provider value={{ token, email, isAuthenticated: Boolean(token), login, register, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
