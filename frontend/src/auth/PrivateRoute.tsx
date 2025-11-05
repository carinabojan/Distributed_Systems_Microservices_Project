import React from 'react';
import { Navigate } from 'react-router-dom';
import { useAuth } from './AuthContext';

const PrivateRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const { token, ready } = useAuth();
    if (!ready) return null;
    if (!token) return <Navigate to="/login" replace />;
    return <>{children}</>;
};

export default PrivateRoute;
