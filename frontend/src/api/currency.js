import api from './index'

export const currencyApi = {
    // 获取所有币种状态
    list() {
        return api.get('/api/currency/list')
    },

    // 切换币种状态
    toggleStatus(symbol) {
        return api.post(`/api/currency/toggle/${symbol}`)
    },

    // 更新币种涨跌
    updatePrice(data) {
        return api.post('/api/currency/update-price', data)
    }
}