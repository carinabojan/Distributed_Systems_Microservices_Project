import axios from 'axios';

// Use same-origin by default (Traefik routes /api/* to the services).
// If you deploy API on another host, set VITE_API_URL to that host.
const baseURL = import.meta.env.VITE_API_URL ?? '';

export const api = axios.create({ baseURL });

api.interceptors.request.use((config) => {
    const token = localStorage.getItem('token');
    if (token) {
        config.headers = config.headers || {};
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});

api.interceptors.response.use(
    (r) => r,
    (err) => {
        if (err?.response?.status === 401) {
            localStorage.clear();
            // window.location.href = '/login'; // optional
        }
        return Promise.reject(err);
    }
);
