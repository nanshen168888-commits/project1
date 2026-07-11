import api from './index'

export const paymentApi = {
  create(data) {
    return api.post('/api/payment/create', data)
  },
  status(orderNo) {
    return api.get(`/api/payment/status/${orderNo}`)
  },
  cancel(orderNo) {
    return api.post(`/api/payment/cancel/${orderNo}`)
  },
  userPayments(userId, status) {
    let url = `/api/payment/user/${userId}`
    if (status) url += `?status=${status}`
    return api.get(url)
  }
}
