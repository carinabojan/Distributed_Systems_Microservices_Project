// src/pages/MyDevices.tsx (only the render part shown)
import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout';
import { myDevices } from '../api/deviceApi';
import type { DeviceDTO } from '../types';

const MyDevices: React.FC = () => {
    const [rows, setRows] = useState<DeviceDTO[]>([]);
    useEffect(() => { myDevices().then(setRows).catch(()=>{}); }, []);

    return (
        <Layout>
            <h1 className="mb-2" style={{ fontSize: 28, fontWeight: 800 }}>My Devices</h1>

            <div className="card mt-3">
                <div className="card-header">Overview</div>
                <div className="card-body table-wrap">
                    <table className="table">
                        <thead>
                        <tr>
                            <th>Name</th>
                            <th>Max</th>
                            <th>Description</th>
                        </tr>
                        </thead>
                        <tbody>
                        {rows.length === 0 ? (
                            <tr><td colSpan={3} style={{ padding: 18, textAlign: 'center', color: '#6b7280' }}>No devices</td></tr>
                        ) : rows.map(d => (
                            <tr key={d.id}>
                                <td style={{ fontWeight: 600 }}>{d.name}</td>
                                <td>{d.maxConsumption}</td>
                                <td>{d.description}</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                </div>
            </div>
        </Layout>
    );
};
export default MyDevices;
