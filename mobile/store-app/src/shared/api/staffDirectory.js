import { api } from './client';

export const listStaffProfiles = () => api.get('/store-staff').then((r) => r.data);
export const createStaffProfile = (profile) => api.post('/store-staff', profile).then((r) => r.data);
export const updateStaffProfile = (id, profile) => api.put(`/store-staff/${id}`, profile).then((r) => r.data);
export const deleteStaffProfile = (id) => api.delete(`/store-staff/${id}`);
