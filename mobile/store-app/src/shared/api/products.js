import { api } from './client';

export const listProducts = (params) => api.get('/products', { params }).then((r) => r.data);

export const saveProduct = (data, image) => {
  const form = new FormData();
  form.append('data', JSON.stringify(data));
  if (image) form.append('image', image);
  return api.post('/products', form, { headers: { 'Content-Type': 'multipart/form-data' } }).then((r) => r.data);
};

