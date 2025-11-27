import React, { useEffect, useState } from "react";
import { getHourlyEnergy } from "../api/monitoringApi";
import type { MonitoringEnergyDTO, DeviceDTO } from "../types";
import { listDevices } from "../api/deviceApi";
import { useAuth } from "../auth/AuthContext";
import Layout from "../components/Layout";

import {
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    Tooltip,
    ResponsiveContainer
} from "recharts";

const Monitoring: React.FC = () => {
    const { id: loggedUserId } = useAuth();

    const todayLocal = new Date().toLocaleDateString("en-CA");
    const [day, setDay] = useState<string>(todayLocal);

    const [allDevices, setAllDevices] = useState<DeviceDTO[]>([]);
    const [myDevices, setMyDevices] = useState<DeviceDTO[]>([]);
    const [selectedDevice, setSelectedDevice] = useState<string>("");
    const [data, setData] = useState<MonitoringEnergyDTO[]>([]);

    useEffect(() => {
        listDevices().then(devs => {
            setAllDevices(devs);
            setMyDevices(devs.filter(d => d.userId === loggedUserId));
        });
    }, [loggedUserId]);

    useEffect(() => {
        if (!selectedDevice) return;

        const dev = allDevices.find(d => d.id === selectedDevice);

        if (!dev || dev.userId !== loggedUserId) {
            setData([]);
            return;
        }

        getHourlyEnergy(selectedDevice, day).then(setData);
    }, [selectedDevice, day, loggedUserId, allDevices]);

    const owned = allDevices.find(
        d => d.id === selectedDevice && d.userId === loggedUserId
    );

    return (
        <Layout>
            <div className="container">
                <h1 className="h1">Energy Monitoring</h1>

                <div className="card mt-4">
                    <div className="card-body">

                        <div className="grid" style={{ gridTemplateColumns: "1fr 200px", gap: "20px" }}>
                            <div>
                                <label className="mb-2">Select Device</label>
                                <select
                                    className="select"
                                    value={selectedDevice}
                                    onChange={e => setSelectedDevice(e.target.value)}
                                >
                                    <option value="">Select device</option>
                                    {myDevices.map(d => (
                                        <option key={d.id} value={d.id}>
                                            {d.name}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div>
                                <label className="mb-2">Day</label>
                                <input
                                    type="date"
                                    className="input"
                                    value={day}
                                    onChange={e => setDay(e.target.value)}
                                />
                            </div>
                        </div>

                        {selectedDevice && !owned && (
                            <p className="mt-3" style={{ color: "#dc2626", fontWeight: 600 }}>
                                You do not own this device.
                            </p>
                        )}

                        {myDevices.length === 0 && (
                            <p className="mt-3" style={{ color: "#6b7280" }}>
                                You do not have any devices linked to your account.
                            </p>
                        )}

                        {owned && (
                            <div className="mt-6" style={{ width: "100%", height: 420 }}>
                                <ResponsiveContainer>
                                    <LineChart data={data}>
                                        <CartesianGrid strokeDasharray="3 3" />
                                        <XAxis dataKey="hour" />
                                        <YAxis />
                                        <Tooltip />
                                        <Line type="monotone" dataKey="totalEnergy" stroke="#5b56ff" strokeWidth={2} />
                                    </LineChart>
                                </ResponsiveContainer>
                            </div>
                        )}
                    </div>
                </div>
            </div>
        </Layout>
    );
};

export default Monitoring;
