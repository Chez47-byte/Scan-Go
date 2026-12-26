import { api } from './client';
export const verifyExit = (exitQrPayload) => api.post('/billing/verify-exit', { exitQrPayload }).then((r) => r.data);
export const getSalesSummary = () => api.get('/billing/sales/summary').then((r) => r.data);
export const getSalesBills = (page = 0) => api.get('/billing/sales/bills', { params: { page } }).then((r) => r.data);

