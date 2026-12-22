import { api } from './client';

export const createOrder = (sessionId) => api.post('/billing/orders', { sessionId }).then((r) => r.data);
export const pay = (payload: unknown) => api.post('/billing/pay', payload).then((r) => r.data);
export const history = () => api.get('/billing/history').then((r) => r.data);

