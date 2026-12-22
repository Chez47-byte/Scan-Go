import { api } from './client';

export const getCart = () => api.get('/cart').then((r) => r.data);
export const addCartItem = (barcodeId, quantity = 1) => api.post('/cart/items', { barcodeId, quantity }).then((r) => r.data);
export const updateCartItem = (itemId, quantity) => api.patch(`/cart/items/${itemId}`, { quantity }).then((r) => r.data);

