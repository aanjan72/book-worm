import client from './client'

export const booksApi = {
  list: (params) => client.get('/books', { params }),
  get: (id) => client.get(`/books/${id}`),
  bestsellers: () => client.get('/books/bestsellers'),
  newReleases: () => client.get('/books/new-releases'),
  related: (id) => client.get(`/books/${id}/related`),
  categories: () => client.get('/categories'),
  search: (q, params) => client.get('/search', { params: { q, ...params } }),
}
