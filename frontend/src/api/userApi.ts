import { api } from '../http';
import type {UserDTO, UserDetailsDTO} from '../types';

export async function listUsers(): Promise<UserDTO[]> {
    const { data } = await api.get<UserDTO[]>('/api/users');
    return data;
}

export async function getUser(id: string): Promise<UserDetailsDTO> {
    const { data } = await api.get<UserDetailsDTO>(`/api/users/${id}`);
    return data;
}

export async function updateUser(id: string, dto: UserDetailsDTO): Promise<UserDetailsDTO> {
    const { data } = await api.put<UserDetailsDTO>(`/api/users/${id}`, dto);
    return data;
}

export async function deleteUser(id: string): Promise<void> {
    await api.delete(`/api/users/${id}`);
}

export async function getMe(): Promise<UserDetailsDTO> {
    const { data } = await api.get<UserDetailsDTO>('/api/users/me');
    return data;
}

export async function searchUsers(q: string): Promise<UserDTO[]> {
    const { data } = await api.get<UserDTO[]>('/api/users/search', { params: { q } });
    return data;
}
