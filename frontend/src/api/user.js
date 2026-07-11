import api from './index'

export const userApi = {
  list() {
    return api.get('/api/user/list')
  },
  getById(id) {
    return api.get(`/api/user/${id}`)
  },
  create(data) {
    return api.post('/api/user', data)
  },
  update(id, data) {
    return api.put(`/api/user/${id}`, data)
  },
  delete(id) {
    return api.delete(`/api/user/${id}`)
  }
}
