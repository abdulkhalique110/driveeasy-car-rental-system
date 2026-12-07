import React, { createContext, useContext, useState, useEffect } from 'react';
import axiosClient from '../api/axiosClient';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('crfms_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [loading, setLoading] = useState(false);

  const refreshMe = async () => {
    const token = localStorage.getItem('crfms_token');
    if (!token) return;
    try {
      const { data } = await axiosClient.get('/auth/me');
      setUser(data);
      localStorage.setItem('crfms_user', JSON.stringify(data));
    } catch {
      logout();
    }
  };

  useEffect(() => {
    refreshMe();
  }, []);

  const login = async (username, password) => {
    setLoading(true);
    try {
      const { data } = await axiosClient.post('/auth/login', { username, password });
      localStorage.setItem('crfms_token', data.token);
      localStorage.setItem('crfms_user', JSON.stringify(data.user));
      setUser(data.user);
      return data.user;
    } finally {
      setLoading(false);
    }
  };

  const register = async (payload) => {
    setLoading(true);
    try {
      const { data } = await axiosClient.post('/auth/register', payload);
      localStorage.setItem('crfms_token', data.token);
      localStorage.setItem('crfms_user', JSON.stringify(data.user));
      setUser(data.user);
      return data.user;
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    localStorage.removeItem('crfms_token');
    localStorage.removeItem('crfms_user');
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, refreshMe }}>
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => useContext(AuthContext);
