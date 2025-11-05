import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { adminCreateUser } from '../api/authApi';
import { deleteUser, listUsers, updateUser, getUser } from '../api/userApi';
import type { AdminCreateUserRequest, Role, UserDTO, UserDetailsDTO } from '../types';

const empty: AdminCreateUserRequest = {
    username: '',
    email: '',
    role: 'CLIENT',
    fullName: '',
    age: 18,
    password: '',
};

const Users: React.FC = () => {
    const [rows, setRows] = useState<UserDTO[]>([]);
    const [createForm, setCreate] = useState<AdminCreateUserRequest>(empty);

    const [editId, setEditId] = useState<string | null>(null);
    const [editForm, setEditForm] = useState<UserDetailsDTO | null>(null);

    const [err, setErr] = useState<string | null>(null);
    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);

    const refresh = async () => {
        setLoading(true);
        setErr(null);
        try {
            const data = await listUsers();
            setRows(data);
        } catch (e: any) {
            setErr(e?.response?.data || 'Failed to load users');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => { refresh(); }, []);

    const createSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setSaving(true);
        setErr(null);
        try {
            await adminCreateUser(createForm);
            setCreate(empty);
            await refresh();
        } catch (e: any) {
            setErr(e?.response?.data || 'Create failed');
        } finally {
            setSaving(false);
        }
    };

    const startEdit = async (id: string) => {
        setErr(null);
        try {
            const data = await getUser(id);
            setEditId(id);
            setEditForm(data);
            // scroll to the edit card for convenience
            setTimeout(() => document.getElementById('edit-card')?.scrollIntoView({ behavior: 'smooth' }), 0);
        } catch (e: any) {
            setErr(e?.response?.data || 'Failed to fetch user');
        }
    };

    const editSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!editId || !editForm) return;
        setSaving(true);
        setErr(null);
        try {
            await updateUser(editId, editForm);
            setEditId(null);
            setEditForm(null);
            await refresh();
        } catch (e: any) {
            setErr(e?.response?.data || 'Update failed');
        } finally {
            setSaving(false);
        }
    };

    const remove = async (id: string) => {
        if (!confirm('Delete this user?')) return;
        setErr(null);
        try {
            await deleteUser(id);
            await refresh();
        } catch (e: any) {
            setErr(e?.response?.data || 'Delete failed');
        }
    };

    return (
        <Layout>
            <h1 className="h1">Users</h1>

            {/* Create (ADMIN via auth service) */}
            <form className="card mt-3" onSubmit={createSubmit}>
                <div
                    className="card-body"
                    style={{ display: 'grid', gridTemplateColumns: '1fr 1.4fr 130px 2fr 110px 1.4fr auto', gap: 12 }}
                >
                    <input
                        className="input"
                        placeholder="username"
                        value={createForm.username}
                        onChange={(e) => setCreate({ ...createForm, username: e.target.value })}
                    />
                    <input
                        className="input"
                        placeholder="email"
                        value={createForm.email}
                        onChange={(e) => setCreate({ ...createForm, email: e.target.value })}
                    />
                    <select
                        className="select"
                        value={createForm.role as Role}
                        onChange={(e) => setCreate({ ...createForm, role: e.target.value as Role })}
                    >
                        <option value="CLIENT">CLIENT</option>
                        <option value="ADMIN">ADMIN</option>
                    </select>
                    <input
                        className="input"
                        placeholder="full name"
                        value={createForm.fullName}
                        onChange={(e) => setCreate({ ...createForm, fullName: e.target.value })}
                    />
                    <input
                        className="input"
                        type="number"
                        placeholder="age"
                        value={createForm.age}
                        onChange={(e) => setCreate({ ...createForm, age: Number(e.target.value) })}
                    />
                    <input
                        className="input"
                        type="password"
                        placeholder="password"
                        value={String(createForm.password ?? '')}
                        onChange={(e) => setCreate({ ...createForm, password: e.target.value })}
                    />
                    <button className="btn primary" type="submit" disabled={saving}>
                        {saving ? 'Saving…' : 'Create User'}
                    </button>
                </div>
            </form>

            {/* Edit (User service) */}
            {editId && editForm && (
                <form id="edit-card" className="card mt-4" onSubmit={editSubmit}>
                    <div
                        className="card-body"
                        style={{ display: 'grid', gridTemplateColumns: '1fr 1.4fr 130px 2fr 110px auto', gap: 12 }}
                    >
                        <input
                            className="input"
                            value={editForm.username}
                            onChange={(e) => setEditForm({ ...editForm, username: e.target.value })}
                        />
                        <input
                            className="input"
                            value={editForm.email}
                            onChange={(e) => setEditForm({ ...editForm, email: e.target.value })}
                        />
                        <select
                            className="select"
                            value={editForm.role}
                            onChange={(e) => setEditForm({ ...editForm, role: e.target.value as Role })}
                        >
                            <option value="CLIENT">CLIENT</option>
                            <option value="ADMIN">ADMIN</option>
                        </select>
                        <input
                            className="input"
                            value={editForm.fullName}
                            onChange={(e) => setEditForm({ ...editForm, fullName: e.target.value })}
                        />
                        <input
                            className="input"
                            type="number"
                            value={editForm.age}
                            onChange={(e) => setEditForm({ ...editForm, age: Number(e.target.value) })}
                        />

                        <div className="flex gap-2">
                            <button className="btn primary" type="submit" disabled={saving}>
                                {saving ? 'Saving…' : 'Save'}
                            </button>
                            <button
                                type="button"
                                className="btn"
                                onClick={() => {
                                    setEditId(null);
                                    setEditForm(null);
                                }}
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                </form>
            )}

            {err && (
                <div className="mt-3" style={{ color: '#b91c1c', fontWeight: 600 }}>
                    {err}
                </div>
            )}

            {/* Table */}
            <div className="card mt-4">
                <div className="card-body table-wrap">
                    <table className="table">
                        <thead>
                        <tr>
                            <th>Username</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Age</th>
                            <th className="text-right">Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        {loading ? (
                            <tr><td colSpan={5}>Loading…</td></tr>
                        ) : rows.length === 0 ? (
                            <tr>
                                <td colSpan={5} style={{ padding: 18, textAlign: 'center', color: '#6b7280' }}>No users</td>
                            </tr>
                        ) : (
                            rows.map((u) => (
                                <tr key={u.id}>
                                    <td style={{ fontWeight: 600 }}>{u.username}</td>
                                    <td>{u.email}</td>
                                    <td>{u.role}</td>
                                    <td>{u.age}</td>
                                    <td className="text-right">
                                        <button className="btn" onClick={() => startEdit(u.id!)}>Edit</button>{' '}
                                        <button className="btn" style={{ color: '#dc2626' }} onClick={() => remove(u.id!)}>
                                            Delete
                                        </button>
                                    </td>
                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        </Layout>
    );
};

export default Users;
