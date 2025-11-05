import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import PrivateRoute from './auth/PrivateRoute';
import RoleGate from './auth/RoleGate';
import Dashboard from './pages/Dashboard';
import Login from './pages/Login';
import Register from './pages/Register';
import Users from './pages/Users';
import Profile from './pages/Profile';
import Devices from './pages/Devices';
import MyDevices from './pages/MyDevices';

const App: React.FC = () => (
    <Routes>
        <Route path="/login" element={<Login/>} />
        <Route path="/register" element={<Register/>} />

        <Route path="/" element={<PrivateRoute><Dashboard/></PrivateRoute>} />
        <Route path="/profile" element={<PrivateRoute><RoleGate allow={['CLIENT','ADMIN']}><Profile/></RoleGate></PrivateRoute>} />
        <Route path="/users" element={<PrivateRoute><RoleGate allow={['ADMIN']}><Users/></RoleGate></PrivateRoute>} />
        <Route path="/devices" element={<PrivateRoute><RoleGate allow={['ADMIN']}><Devices/></RoleGate></PrivateRoute>} />
        <Route path="/my-devices" element={<PrivateRoute><RoleGate allow={['CLIENT','ADMIN']}><MyDevices/></RoleGate></PrivateRoute>} />

        <Route path="*" element={<Navigate to="/" />} />
    </Routes>
);
export default App;
