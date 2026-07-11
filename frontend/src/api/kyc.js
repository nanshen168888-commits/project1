import api from './index'

export const kycApi = {
  submit(data) {
    return api.post('/api/kyc/submit', data)
  },
  status(userId) {
    return api.get(`/api/kyc/status/${userId}`)
  },
  audit(data) {
    return api.post('/api/kyc/audit', data)
  },
  pending() {
    return api.get('/api/kyc/pending')
  },
  list(status) {
    let url = '/api/kyc/list'
    if (status) url += `?status=${status}`
    return api.get(url)
  }
}
