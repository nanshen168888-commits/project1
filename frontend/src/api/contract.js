import api from './index'

export const contractApi = {
  create(data) {
    return api.post('/api/contract', data)
  },
  getById(id) {
    return api.get(`/api/contract/${id}`)
  },
  update(id, data) {
    return api.put(`/api/contract/${id}`, data)
  },
  sign(data) {
    return api.post('/api/contract/sign', data)
  },
  cancel(id, remark) {
    return api.delete(`/api/contract/${id}?remark=${remark || ''}`)
  },
  getUserContracts(userId, status) {
    let url = `/api/contract/user/${userId}`
    if (status) url += `?status=${status}`
    return api.get(url)
  }
}
