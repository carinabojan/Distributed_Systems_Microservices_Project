import React, { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { login as apiLogin } from '../api/authApi';
import type {Role} from '../types';

type AuthState = {
    token: string | null;
    id: string | null;   // from JWT sub
    role: Role | null;   // from JWT claim
    ready: boolean;
};
type Ctx = AuthState & { login: (u: string, p: string) => Promise<void>; logout: () => void; };

function decodeJwt(token: string): { id: string; role: Role } | null {
    try {
        const [, payload] = token.split('.');
        const json = JSON.parse(atob(payload));
        const id = json.sub as string;
        const role = json.role as Role;
        if (!id || !role) return null;
        return { id, role };
    } catch { return null; }
}

const AuthCtx = createContext<Ctx | null>(null);
export const useAuth = () => {
    const v = useContext(AuthCtx);
    if (!v) throw new Error('useAuth must be used within <AuthProvider/>');
    return v;
};

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
    const [token, setToken] = useState<string | null>(localStorage.getItem('token'));
    const [id, setId] = useState<string | null>(localStorage.getItem('id'));
    const [role, setRole] = useState<Role | null>((localStorage.getItem('role') as Role) || null);
    const [ready, setReady] = useState(false);

    useEffect(() => {
        if (token) {
            const decoded = decodeJwt(token);
            if (decoded) {
                setId(decoded.id); setRole(decoded.role);
                localStorage.setItem('id', decoded.id);
                localStorage.setItem('role', decoded.role);
            }
        }
        setReady(true);
    }, []); // run once on mount

    const login = async (usernameOrEmail: string, password: string) => {
        const res = await apiLogin({ usernameOrEmail, password });
        const t = res.accessToken;
        localStorage.setItem('token', t);
        setToken(t);
        const decoded = decodeJwt(t);
        if (decoded) {
            setId(decoded.id); setRole(decoded.role);
            localStorage.setItem('id', decoded.id);
            localStorage.setItem('role', decoded.role);
        }
    };

    const logout = () => { localStorage.clear(); setToken(null); setId(null); setRole(null); };

    const value = useMemo(() => ({ token, id, role, ready, login, logout }), [token, id, role, ready]);
    return <AuthCtx.Provider value={value}>{children}</AuthCtx.Provider>;
};
