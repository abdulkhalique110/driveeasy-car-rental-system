import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, allowedRoles }) {
  const { user } = useAuth();
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (allowedRoles && !allowedRoles.includes(user.role)) {
    const homeMap = {
      CUSTOMER: '/customer',
      BRANCH_STAFF: '/staff',
      DRIVER: '/driver',
      FLEET_MANAGER: '/manager',
      ADMIN: '/admin',
    };
    return <Navigate to={homeMap[user.role] || '/login'} replace />;
  }
  return children;
}
