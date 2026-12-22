import { api } from './client';
export const verifyExit = (exitQrPayload) => api.post('/billing/verify-exit', { exitQrPayload }).then((r) => r.data);

