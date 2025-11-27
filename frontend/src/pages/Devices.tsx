import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import type { DeviceDTO, UserDTO } from '../types';
import { createDevice, deleteDevice, listDevices, updateDevice } from '../api/deviceApi';
import { listUsers } from '../api/userApi';
import { useAuth } from '../auth/AuthContext';

const empty: DeviceDTO = {
    name: '',
    maxConsumption: 0,
    userId: null,
    description: ''
};

const Devices: React.FC = () => {
    const { id: myId, role } = useAuth();
    const [rows, setRows] = useState<DeviceDTO[]>([]);
    const [form, setForm] = useState<DeviceDTO>(empty);
    const [editingId, setEditingId] = useState<string | null>(null);
    const [users, setUsers] = useState<UserDTO[]>([]);

    const refresh = async () => {
        const [devices, allUsers] = await Promise.all([
            listDevices(),
            listUsers().catch(() => [])
        ]);

        setRows(devices);
        setUsers(allUsers);
    };

    useEffect(() => {
        refresh();
    }, []);

    const submit = async (e: React.FormEvent) => {
        e.preventDefault();

        if (editingId) await updateDevice(editingId, form);
        else await createDevice(form);

        setForm(empty);
        setEditingId(null);
        refresh();
    };

    const startEdit = (d: DeviceDTO) => {
        setEditingId(d.id!);
        setForm({ ...d });
    };

    const assign = async (device: DeviceDTO, userId: string | null) => {
        await updateDevice(device.id!, { ...device, userId });
        refresh();
    };

    return (
        <Layout>
            <h1 className="mb-2" style={{ fontSize: 28, fontWeight: 800 }}>Devices</h1>

            <p className="mb-3" style={{ color: '#4b5563' }}>
                current userId: <code>{myId}</code> | role: <b>{role}</b>
            </p>

            {/* FORM */}
            <form className="card mt-4" onSubmit={submit}>
                <div className="card-body"
                     style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 2fr 1fr auto', gap: 12 }}>

                    <input className="input"
                           placeholder="Name"
                           value={form.name}
                           onChange={e => setForm({ ...form, name: e.target.value })} />

                    <input className="input"
                           type="number"
                           placeholder="Max consumption"
                           value={form.maxConsumption}
                           onChange={e => setForm({ ...form, maxConsumption: Number(e.target.value) })} />

                    <input className="input"
                           placeholder="Description"
                           value={form.description}
                           onChange={e => setForm({ ...form, description: e.target.value })} />

                    <select className="select"
                            value={form.userId || ''}
                            onChange={e => setForm({
                                ...form,
                                userId: e.target.value === '' ? null : e.target.value
                            })}>
                        <option value="">(unassigned)</option>
                        {users.map(u => (
                            <option key={u.id} value={u.id}>{u.username}</option>
                        ))}
                    </select>

                    <button className="btn primary" type="submit">
                        {editingId ? 'Update' : 'Create'}
                    </button>
                </div>
            </form>

            {/* TABLE */}
            <div className="card mt-4">
                <div className="card-body table-wrap">
                    <table className="table">
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Max</th>
                            <th>Assigned To</th>
                            <th>Description</th>
                            <th>Actions</th>
                        </tr>
                        </thead>

                        <tbody>
                        {rows.length === 0 ? (
                            <tr><td colSpan={5}>No devices</td></tr>
                        ) : rows.map(d => (
                            <tr key={d.id}>
                                <td>{d.name}</td>
                                <td>{d.maxConsumption}</td>

                                <td>
                                    <select className="select"
                                            value={d.userId || ''}
                                            onChange={e =>
                                                assign(d, e.target.value === '' ? null : e.target.value)
                                            }>
                                        <option value="">(unassigned)</option>
                                        {users.map(u => (
                                            <option key={u.id} value={u.id}>{u.username}</option>
                                        ))}
                                    </select>
                                </td>

                                <td>{d.description}</td>

                                <td className="text-right">
                                    <button className="btn" onClick={() => startEdit(d)}>Edit</button>{' '}
                                    <button className="btn" style={{ color: '#dc2626' }}
                                            onClick={async () => { await deleteDevice(d.id!); refresh(); }}>
                                        Delete
                                    </button>
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </Layout>
    );
};

export default Devices;
