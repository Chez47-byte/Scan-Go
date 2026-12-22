import axios from 'axios';
import { getToken } from '../utils/tokenStore';
export const api = axios.create({ baseURL: process.env.EXPO_PUBLIC_API_URL });
api.interceptors.request.use(async (config) => {
  const token = await getToken('accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

