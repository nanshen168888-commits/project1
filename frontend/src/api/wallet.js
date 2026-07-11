import api from './index'

export const walletApi = {
  create(userId, currency = 'USDT') {
    return api.post(`/api/wallet/create?userId=${userId}&currency=${currency}`)
  },
  balance(userId, currency = 'USDT') {
    return api.get(`/api/wallet/balance?userId=${userId}&currency=${currency}`)
  },
  recharge(data) {
    return api.post('/api/wallet/recharge', data)
  },
  withdraw(data) {
    return api.post('/api/wallet/withdraw', data)
  },
  transactions(userId, type, status) {
    let url = `/api/wallet/transactions?userId=${userId}`
    if (type) url += `&type=${type}`
    if (status) url += `&status=${status}`
    return api.get(url)
  }
}
