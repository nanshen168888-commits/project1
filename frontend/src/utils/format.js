export const format = {
  date(date, pattern = 'YYYY-MM-DD HH:mm:ss') {
    if (!date) return '-'
    const d = new Date(date)
    const year = d.getFullYear()
    const month = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    const hours = String(d.getHours()).padStart(2, '0')
    const minutes = String(d.getMinutes()).padStart(2, '0')
    const seconds = String(d.getSeconds()).padStart(2, '0')
    
    return pattern
      .replace('YYYY', year)
      .replace('MM', month)
      .replace('DD', day)
      .replace('HH', hours)
      .replace('mm', minutes)
      .replace('ss', seconds)
  },
  
  money(amount, currency = '¥') {
    if (amount === null || amount === undefined) return '-'
    return `${currency}${Number(amount).toFixed(2)}`
  },
  
  status(status, map) {
    if (!map) return status
    return map[status] || status
  }
}
