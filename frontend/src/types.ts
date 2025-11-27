export type Role = 'ADMIN' | 'CLIENT';

export interface TokenResponse {
    accessToken: string;
    tokenType: string; // "Bearer"
    expiresIn: number;
}

export interface LoginRequest {
    usernameOrEmail: string;
    password: string;
}

export interface SignupRequest {
    username: string;
    email: string;
    password: string;
    fullName: string;
    age: number;
}

export interface AdminCreateUserRequest {
    username: string;
    email: string;
    role: Role | string;
    fullName: string;
    age: number;
    password: string | number;
}

export interface AuthUserResponse {
    id: string;       // UUID
    username: string;
    email: string;
    role: Role;
}

/** User service list view */
export interface UserDTO {
    id: string;
    username: string;
    email: string;
    role: Role;
    age: number;
}

/** User service details (create/update) */
export interface UserDetailsDTO {
    id: string;
    username: string;
    email: string;
    fullName: string;
    role: Role;
    age: number;
}

export interface DeviceDTO {
    id?: string;
    name: string;
    maxConsumption: number;
    userId: string | null;
    description?: string;
}

export interface MonitoringEnergyDTO {
    hour: string;         // Example: "2025-02-20 14:00"
    totalEnergy: number;  // Aggregated kWh for that hour
}