import client from './client'

export const ordersApi = {
  place: (data) => client.post('/orders', data),
  list: (params) => client.get('/orders', { params }),
  get: (id) => client.get(`/orders/${id}`),
  cancel: (id) => client.post(`/orders/${id}/cancel`),
  getShipment: (orderId) => client.get(`/shipments/order/${orderId}`),
  getTracking: (shipmentId) => client.get(`/shipments/${shipmentId}/tracking`),
}
