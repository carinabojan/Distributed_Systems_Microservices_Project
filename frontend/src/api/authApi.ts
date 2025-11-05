import { api } from '../http';
import type {AdminCreateUserRequest, AuthUserResponse, LoginRequest, SignupRequest, TokenResponse} from '../types';

export async function login(req: LoginRequest): Promise<TokenResponse> {
    const { data } = await api.post<TokenResponse>('/api/auth/login', req);
    return data;
}

export async function registerClient(req: SignupRequest): Promise<AuthUserResponse> {
    const { data } = await api.post<AuthUserResponse>('/api/auth/register', req);
    return data;
}

export async function adminCreateUser(req: AdminCreateUserRequest): Promise<AuthUserResponse> {
    const { data } = await api.post<AuthUserResponse>('/api/auth/admin/users', req);
    return data;
}
