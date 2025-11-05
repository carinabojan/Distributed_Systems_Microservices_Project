import React, { useState } from 'react';
import Layout from '../components/Layout';
import { useAuth } from '../auth/AuthContext';
import { Link, useNavigate } from 'react-router-dom';

const Login: React.FC = () => {
    const { login } = useAuth();
    const nav = useNavigate();
    const [usernameOrEmail, setU] = useState('');
    const [password, setP] = useState('');
    const [err, setErr] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);

    const submit = async (e: React.FormEvent) => {
        e.preventDefault();
        setErr(null);
        setSaving(true);
        try {
            await login(usernameOrEmail, password);
            nav('/');
        } catch (e: any) {
            setErr(e?.response?.data || 'Login failed');
        } finally {
            setSaving(false);
        }
    };

    return (
        <Layout>
            <h1 className="h1">Login</h1>

            <form className="card mt-3" onSubmit={submit}>
                <div
                    className="card-body"
                    style={{ display: 'grid', gap: 12, maxWidth: 520 }}
                >
                    <label>
                        <div style={{ fontSize: 13, marginBottom: 6, color: '#4b5563' }}>
                            Username or Email
                        </div>
                        <input
                            className="input"
                            value={usernameOrEmail}
                            onChange={(e) => setU(e.target.value)}
                            required
                        />
                    </label>

                    <label>
                        <div style={{ fontSize: 13, marginBottom: 6, color: '#4b5563' }}>
                            Password
                        </div>
                        <input
                            className="input"
                            type="password"
                            value={password}
                            onChange={(e) => setP(e.target.value)}
                            required
                        />
                    </label>

                    {err && (
                        <div className="mt-2" style={{ color: '#b91c1c', fontWeight: 600 }}>
                            {err}
                        </div>
                    )}

                    <button className="btn primary" type="submit" disabled={saving}>
                        {saving ? 'Signing in…' : 'Sign in'}
                    </button>
                </div>
            </form>

            <div className="mt-3" style={{ fontSize: 14 }}>
                No account?{' '}
                <Link to="/register" style={{ color: '#4f46e5', fontWeight: 700 }}>
                    Register (Client)
                </Link>
            </div>
        </Layout>
    );
};

export default Login;
