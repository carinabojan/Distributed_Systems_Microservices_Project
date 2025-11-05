import React from 'react';
import { useAuth } from './AuthContext';
import type {Role} from '../types';

const RoleGate: React.FC<{ allow: Role[]; children: React.ReactNode; fallback?: React.ReactNode }> = ({ allow, children, fallback = null }) => {
    const { role } = useAuth();
    if (role && allow.includes(role)) return <>{children}</>;
    return <>{fallback}</>;
};

export default RoleGate;
