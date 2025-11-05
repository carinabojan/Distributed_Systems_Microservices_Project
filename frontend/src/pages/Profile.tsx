import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { getMe } from '../api/userApi';
import type { Role, UserDetailsDTO } from '../types';

function readFromStorage(): { id: string | null; role: Role | null } {
    return {
        id: localStorage.getItem('id'),
        role: (localStorage.getItem('role') as Role) ?? null,
    };
}

const Profile: React.FC = () => {
    const [{ id, role }, setState] = useState<{ id: string | null; role: Role | null }>({ id: null, role: null });
    const [details, setDetails] = useState<UserDetailsDTO | null>(null);
    const [loading, setLoading] = useState(false);
    const [err, setErr] = useState<string | null>(null);

    useEffect(() => {
        const s = readFromStorage();
        setState(s);

        if (!s.id) return;

        setLoading(true);
        setErr(null);
        getMe()
            .then((me) => {
                setDetails(me);
                // show server-truth id/role in the header box
                setState({ id: me.id, role: (me.role as Role) ?? null });
            })
            .catch((e) => {
                console.error('/users/me failed', e);
                setErr('Could not load profile');
            })
            .finally(() => setLoading(false));
    }, []);

    return (
        <Layout>
            <h1 className="text-xl font-semibold mb-3">My Profile</h1>

            <div className="border rounded p-3 mb-4">
                <div><b>Id:</b> {id || '-'}</div>
                <div><b>Role:</b> {role || '-'}</div>
            </div>

            {!id && <div className="text-red-500">You’re not logged in.</div>}
            {loading && <div>Loading…</div>}
            {err && <div className="text-red-500">{err}</div>}

            {details && (
                <div className="border rounded p-3 space-y-1">
                    <div><b>Username:</b> {details.username}</div>
                    <div><b>Email:</b> {details.email}</div>
                    <div><b>Full name:</b> {details.fullName}</div>
                    <div><b>Age:</b> {details.age}</div>
                </div>
            )}
        </Layout>
    );
};

export default Profile;
