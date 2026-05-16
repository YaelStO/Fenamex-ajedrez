import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' }
})

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/admin/login'
    }
    return Promise.reject(err)
  }
)

export const authAPI = {
  login: (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
  me: () => api.get('/auth/me')
}

export const postsAPI = {
  getAll: () => api.get('/posts'),
  getById: (id) => api.get(`/posts/${id}`),
  create: (data) => api.post('/posts', data, { headers: { 'Content-Type': 'multipart/form-data' } }),
  update: (id, data) => api.put(`/posts/${id}`, data, { headers: { 'Content-Type': 'multipart/form-data' } }),
  delete: (id) => api.delete(`/posts/${id}`)
}

export const ratingsAPI = {
  upload: (file, type) => {
    const fd = new FormData()
    fd.append('file', file)
    return api.post(`/ratings/upload/${type}`, fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
  search: (q) => api.get('/ratings/search', { params: { q } }),
  download: (type) => api.get('/ratings/download', {
    params: { type }, responseType: 'blob'
  })
}

export const membersAPI = {
  getAll: () => api.get('/members'),
  getById: (id) => api.get(`/members/${id}`),
  create: (data) => api.post('/members', data, { headers: { 'Content-Type': 'multipart/form-data' } }),
  update: (id, data) => api.put(`/members/${id}`, data, { headers: { 'Content-Type': 'multipart/form-data' } }),
  delete: (id) => api.delete(`/members/${id}`),
  search: (q) => api.get('/members/search', { params: { q } }),
  validate: (id) => api.post(`/members/${id}/validate`),
  getPending: () => api.get('/members/pending-validation'),
  getCredential: (id) => api.get(`/members/${id}/credential`, { responseType: 'blob' })
}

export const clubsAPI = {
  getAll: () => api.get('/clubs'),
  getById: (id) => api.get(`/clubs/${id}`),
  create: (data) => api.post('/clubs', data),
  delete: (id) => api.delete(`/clubs/${id}`),
  getByAssociation: (id) => api.get(`/clubs/by-association/${id}`),
  getAssociations: () => api.get('/clubs/associations'),
  createAssociation: (data) => api.post('/clubs/associations', data),
  getAssociation: (id) => api.get(`/clubs/associations/${id}`)
}

export default api
