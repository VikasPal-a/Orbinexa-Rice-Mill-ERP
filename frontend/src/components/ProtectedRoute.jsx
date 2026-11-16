import React from 'react';
import { Navigate } from 'react-router-dom';
import { Alert, Box } from '@mui/material';
import { useAuth } from '../context/AuthContext';

export const ProtectedRoute = ({ children, requiredPermissions = [] }) => {
  const { user, hasAnyPermission } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (requiredPermissions.length > 0 && !hasAnyPermission(requiredPermissions)) {
    return <Box p={3}><Alert severity="error">Access Denied: Insufficient permissions.</Alert></Box>;
  }
  return children;
};
