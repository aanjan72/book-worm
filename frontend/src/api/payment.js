import client from './client'

export const paymentApi = {
  pay: (data) => client.post('/payments', data),
  get: (id) => client.get(`/payments/${id}`),
}
