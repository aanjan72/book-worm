import client from './client'

export const userApi = {
  getProfile: () => client.get('/users/me'),
  getAddresses: () => client.get('/users/me/addresses'),
  addAddress: (data) => client.post('/users/me/addresses', data),
  updateAddress: (id, data) => client.put(`/users/me/addresses/${id}`, data),
  deleteAddress: (id) => client.delete(`/users/me/addresses/${id}`),
  getWishlist: () => client.get('/wishlist'),
  addToWishlist: (bookId) => client.post('/wishlist/items', { bookId }),
  removeFromWishlist: (itemId) => client.delete(`/wishlist/items/${itemId}`),
  getRecommendations: () => client.get('/recommendations'),
}
