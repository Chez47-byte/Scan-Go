import { api } from './client';

export const getProduct = (barcodeId) => api.get(`/products/${barcodeId}`).then((r) => r.data);

