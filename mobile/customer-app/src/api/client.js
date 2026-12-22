import axios from 'axios';
import { getToken, setToken } from '../utils/tokenStore';

export const api = axios.create({ baseURL: process.env.EXPO_PUBLIC_API_URL });

api.interceptors.request.use(async (config) => {
  const token = await getToken('accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(undefined, async (error) => {
  if (error.response?.status === 401 && !error.config._retry) {
    error.config._retry = true;
    const refreshToken = await getToken('refreshToken');
    const res = await axios.post(`${process.env.EXPO_PUBLIC_API_URL}/auth/refresh`, { refreshToken });
    await setToken('accessToken', res.data.accessToken);
    error.config.headers.Authorization = `Bearer ${res.data.accessToken}`;
    return api(error.config);
  }
  return Promise.reject(error);
});

