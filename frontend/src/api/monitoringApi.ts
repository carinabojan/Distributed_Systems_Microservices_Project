// src/api/monitoringApi.ts

const GATEWAY = "http://localhost";

export async function getHourlyEnergy(deviceId: string, day: string) {
    const url = `${GATEWAY}/api/monitoring/devices/${deviceId}/energy?day=${day}`;

    const res = await fetch(url, {
        headers: {
            'Authorization': 'Bearer ' + localStorage.getItem('token')
        }
    });

    if (!res.ok) {
        console.error("Monitoring error:", await res.text());
        throw new Error("Failed to fetch monitoring data");
    }

    return res.json();
}
