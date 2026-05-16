import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
})

export const postsAPI = {
  getPublished: () => api.get('/posts/public'),
  getById: (id) => api.get(`/posts/${id}`)
}

export const ratingsAPI = {
  search: (q) => api.get('/ratings/search', { params: { q } }),
  download: (type) => api.get('/ratings/download', {
    params: { type },
    responseType: 'blob'
  })
}

export const membersAPI = {
  search: (q) => api.get('/members/search', { params: { q } }),
  getById: (id) => api.get(`/members/${id}`),
  getCredential: (id) => api.get(`/members/${id}/credential`, {
    responseType: 'blob'
  })
}

export const clubsAPI = {
  getAll: () => api.get('/clubs'),
  getAssociations: () => api.get('/clubs/associations')
}

export default api
