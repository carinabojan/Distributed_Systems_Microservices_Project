import React from 'react';
import Layout from '../components/Layout';
import RoleGate from '../auth/RoleGate';

const Dashboard: React.FC = () => (
    <Layout>
        <h1 className="text-2xl font-bold mb-2">Dashboard</h1>
        <RoleGate allow={['ADMIN']}>
            <p>As <b>ADMIN</b>, manage Users & Devices from the nav.</p>
        </RoleGate>
        <RoleGate allow={['CLIENT','ADMIN']}>
            <p>Check <b>My Devices</b> to see devices linked to your account.</p>
        </RoleGate>
    </Layout>
);
export default Dashboard;
