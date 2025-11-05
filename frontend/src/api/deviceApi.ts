import { api } from '../http';
import type {DeviceDTO} from '../types';

export async function listDevices(): Promise<DeviceDTO[]> {
    const { data } = await api.get<DeviceDTO[]>('/api/devices');
    return data;
}

export async function createDevice(dto: DeviceDTO): Promise<DeviceDTO> {
    const { data } = await api.post<DeviceDTO>('/api/devices', dto);
    return data;
}

export async function updateDevice(id: string, dto: DeviceDTO): Promise<DeviceDTO> {
    const { data } = await api.put<DeviceDTO>(`/api/devices/${id}`, dto);
    return data;
}

export async function deleteDevice(id: string): Promise<void> {
    await api.delete(`/api/devices/${id}`);
}

export async function myDevices() {
    const { data } = await api.get('/api/devices/mine');
    return data;
}
