import api from './index'

export const systemApi = {
  info() {
    return api.get('/api/system/info')
  },
  stats() {
    return api.get('/api/system/stats')
  },
  config(key) {
    return api.get(`/api/system/config/${key}`)
  },
  configValue(key, defaultValue) {
    let url = `/api/system/config/value/${key}`
    if (defaultValue) url += `?defaultValue=${defaultValue}`
    return api.get(url)
  },
  configList(group) {
    let url = '/api/system/config/list'
    if (group) url += `?group=${group}`
    return api.get(url)
  },
  updateConfig(key, data) {
    return api.put(`/api/system/config/${key}`, data)
  },
  refreshCache() {
    return api.post('/api/system/config/refresh')
  }
}
