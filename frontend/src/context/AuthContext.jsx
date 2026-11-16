import React, { createContext, useContext, useState } from 'react';
import { erpApi } from '../api/erpApi';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('orbx_user');
    return saved ? JSON.parse(saved) : null;
  });

  const login = async (credentials) => {
    const data = await erpApi.login(credentials);
    localStorage.setItem('orbx_token', data.token);
    const profile = { username: data.username, role: data.role, permissions: data.permissions };
    localStorage.setItem('orbx_user', JSON.stringify(profile));
    setUser(profile);
    return profile;
  };

  const logout = () => {
    localStorage.removeItem('orbx_token');
    localStorage.removeItem('orbx_user');
    setUser(null);
  };

  const hasPermission = (perm) => Boolean(user && (user.permissions?.includes(perm) || user.role === 'Admin'));
  const hasAnyPermission = (perms = []) => !perms.length || perms.some((p) => hasPermission(p));

  return (
    <AuthContext.Provider value={{ user, login, logout, hasPermission, hasAnyPermission }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
