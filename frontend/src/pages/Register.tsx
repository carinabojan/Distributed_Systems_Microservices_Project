import React, { useState } from 'react';
import Layout from '../components/Layout';
import { registerClient } from '../api/authApi';

const Register: React.FC = () => {
    const [form, setForm] = useState({
        username: '',
        email: '',
        password: '',
        fullName: '',
        age: 18,
    });
    const [err, setErr] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);

    const onChange = (k: keyof typeof form, v: any) =>
        setForm({ ...form, [k]: v });

    const submit = async (e: React.FormEvent) => {
        e.preventDefault();
        setErr(null);
        setSaving(true);
        try {
            await registerClient(form);
            // success → go to login
            window.location.href = '/login';
        } catch (e: any) {
            setErr(e?.response?.data || 'Register failed');
        } finally {
            setSaving(false);
        }
    };

    return (
        <Layout>
            <h1 className="h1">Register (Client)</h1>

            <form className="card mt-3" onSubmit={submit}>
                <div
                    className="card-body"
                    style={{
                        display: 'grid',
                        gridTemplateColumns: '1.2fr 1.6fr 2fr 120px 2fr auto',
                        gap: 12,
                    }}
                >
                    <input
                        className="input"
                        placeholder="username"
                        value={form.username}
                        onChange={(e) => onChange('username', e.target.value)}
                        required
                    />
                    <input
                        className="input"
                        type="email"
                        placeholder="email"
                        value={form.email}
                        onChange={(e) => onChange('email', e.target.value)}
                        required
                    />
                    <input
                        className="input"
                        placeholder="full name"
                        value={form.fullName}
                        onChange={(e) => onChange('fullName', e.target.value)}
                        required
                    />
                    <input
                        className="input"
                        type="number"
                        min={0}
                        placeholder="age"
                        value={form.age}
                        onChange={(e) => onChange('age', Number(e.target.value))}
                        required
                    />
                    <input
                        className="input"
                        type="password"
                        placeholder="password"
                        value={form.password}
                        onChange={(e) => onChange('password', e.target.value)}
                        required
                    />
                    <button className="btn primary" type="submit" disabled={saving}>
                        {saving ? 'Creating…' : 'Create account'}
                    </button>
                </div>

                {err && (
                    <div className="mt-3" style={{ color: '#b91c1c', fontWeight: 600 }}>
                        {err}
                    </div>
                )}
            </form>
        </Layout>
    );
};

export default Register;
