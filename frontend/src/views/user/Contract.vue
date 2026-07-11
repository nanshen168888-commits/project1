<template>
  <div class="contract-page">
    <!-- ========== 顶部：币种 + 杠杆 ========== -->
    <div class="contract-header">
      <div class="symbol-selector" @click="toggleSymbolList">
        <span class="symbol-name">{{ currentSymbol }}</span>
        <span class="symbol-status" :class="currentCurrencyStatus ? 'online' : 'offline'">
          {{ currentCurrencyStatus ? '🟢 可交易' : '🔴 暂停' }}
        </span>
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="6 9 12 15 18 9"></polyline>
        </svg>
      </div>
      <div v-if="showSymbolList" class="dropdown-list" @click.stop>
        <div
            v-for="item in symbols"
            :key="item.symbol"
            class="dropdown-item"
            @click="selectSymbol(item)"
        >
          <span>{{ item.symbol }}</span>
          <span class="dropdown-status" :class="item.status === 'active' ? 'online' : 'offline'">
            {{ item.status === 'active' ? '🟢' : '🔴' }}
          </span>
        </div>
      </div>

      <div class="leverage-selector" @click="showLeverageList = !showLeverageList">
        <span>杠杆 {{ currentLeverage }}x</span>
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="6 9 12 15 18 9"></polyline>
        </svg>
      </div>
      <div v-if="showLeverageList" class="dropdown-list" @click.stop>
        <div v-for="item in leverages" :key="item" class="dropdown-item" @click="selectLeverage(item)">
          {{ item }}x
        </div>
      </div>
    </div>

    <!-- ========== K线图 ========== -->
    <div class="chart-container">
      <div id="chart"></div>
    </div>

    <!-- ========== 交易面板 ========== -->
    <div class="trade-panel">
      <div class="trade-type">
        <button class="btn-long" :class="{ active: tradeType === 'long' }" @click="tradeType = 'long'">
          开多
        </button>
        <button class="btn-short" :class="{ active: tradeType === 'short' }" @click="tradeType = 'short'">
          开空
        </button>
      </div>

      <div class="trade-price">
        <span>价格：</span>
        <span class="price-value">${{ currentPrice.toFixed(2) }}</span>
        <span class="price-usdt">USDT</span>
      </div>

      <div class="trade-input">
        <span>数量</span>
        <input type="number" v-model.number="quantity" :min="0.01" step="0.01" class="trade-input-number" />
        <div class="trade-total">
          所需保证金：<span class="total-value">{{ (quantity * currentPrice / currentLeverage).toFixed(2) }}</span> USDT
        </div>
        <div class="trade-margin">
          保证金比例：<span class="margin-value">50%</span>
        </div>
      </div>

      <button class="btn-open" :class="tradeType === 'long' ? 'btn-long-bg' : 'btn-short-bg'" @click="openPosition">
        开仓
      </button>
    </div>

    <!-- ========== 当前持仓 ========== -->
    <div class="positions-section">
      <div class="positions-header">
        <span>当前持仓（{{ positions.length }}）</span>
        <button class="btn-history" @click="goToHistory">📜 历史记录</button>
      </div>
      <table class="positions-table">
        <thead>
        <tr>
          <th>方向</th>
          <th>币种</th>
          <th>数量</th>
          <th>开仓价</th>
          <th>当前价</th>
          <th>盈亏</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-if="loading">
          <td colspan="7" style="text-align:center;color:#666;">加载中...</td>
        </tr>
        <tr v-else-if="positions.length === 0">
          <td colspan="7" style="text-align:center;color:#666;">暂无持仓</td>
        </tr>
        <tr v-for="row in positions" :key="row.id">
          <td :style="{ color: row.side === 'long' ? '#00c853' : '#ff1744' }">
            {{ row.side === 'long' ? '多' : '空' }}
          </td>
          <td>{{ row.symbol }}</td>
          <td>{{ row.quantity }}</td>
          <td>{{ row.entryPrice }}</td>
          <td>{{ row.currentPrice || row.entryPrice }}</td>
          <td :style="{ color: (row.pnl || 0) >= 0 ? '#00c853' : '#ff1744' }">
            {{ (row.pnl || 0) >= 0 ? '+' : '' }}{{ (row.pnl || 0).toFixed(2) }}
          </td>
          <td>
            <button class="btn-close" @click="closePosition(row)">平仓</button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useRouter } from 'vue-router'

const router = useRouter()
const userStore = useUserStore()
let chart = null
let candlestickSeries = null
let priceData = []

// ========== 状态 ==========
const currentSymbol = ref('BTC/USDT')
const currentLeverage = ref(20)
const currentPrice = ref(65000)
const tradeType = ref('long')
const quantity = ref(0.01)
const showSymbolList = ref(false)
const showLeverageList = ref(false)
const loading = ref(false)

const leverages = [1, 5, 10, 20, 50, 100]

// ========== 币种数据 ==========
const currencies = ref([
  { symbol: 'BTC/USDT', status: 'active' },
  { symbol: 'ETH/USDT', status: 'active' },
  { symbol: 'XRP/USDT', status: 'active' },
  { symbol: 'SOL/USDT', status: 'paused' }
])

// ========== 计算属性 ==========
const symbols = computed(() => {
  return currencies.value
})

const currentCurrencyStatus = computed(() => {
  const found = currencies.value.find(c => c.symbol === currentSymbol.value)
  return found ? found.status === 'active' : true
})

const positions = ref([])

// ========== API 调用 ==========
const contractOrderApi = {
  openOrder(data) {
    return fetch('/api/contract-order/open', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: JSON.stringify(data)
    }).then(res => res.json())
  },
  closeOrder(id) {
    return fetch(`/api/contract-order/close/${id}`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    }).then(res => res.json())
  },
  getPositions(userId) {
    return fetch(`/api/contract-order/list/${userId}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    }).then(res => res.json())
  }
}

// ========== 加载数据 ==========
const loadPositions = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  loading.value = true
  try {
    const res = await contractOrderApi.getPositions(userId)
    if (res.code === 200) {
      positions.value = res.data || []
    }
  } catch (e) {
    console.error('加载持仓失败', e)
  } finally {
    loading.value = false
  }
}

// ========== K线图 ==========
const initChart = () => {
  const container = document.getElementById('chart')
  if (!container) return
  if (chart) { chart.remove(); chart = null }

  import('lightweight-charts').then(({ createChart }) => {
    chart = createChart(container, {
      width: container.clientWidth || 600,
      height: 450,
      layout: { background: { color: '#1a1a2e' }, textColor: '#d1d4dc' },
      grid: { vertLines: { color: '#2a2a3e' }, horzLines: { color: '#2a2a3e' } },
      timeScale: { timeVisible: true, secondsVisible: false }
    })

    candlestickSeries = chart.addCandlestickSeries({
      upColor: '#00c853',
      downColor: '#ff1744',
      borderVisible: false,
      wickUpColor: '#00c853',
      wickDownColor: '#ff1744'
    })

    priceData = generateMockData(100)
    candlestickSeries.setData(priceData)

    const volumeSeries = chart.addHistogramSeries({
      color: '#26a69a',
      priceFormat: { type: 'volume' },
      priceScaleId: ''
    })
    const volumeData = priceData.map((item) => ({
      time: item.time,
      value: Math.random() * 1000 + 200,
      color: item.close > item.open ? '#00c853' : '#ff1744'
    }))
    volumeSeries.setData(volumeData)

    const resize = () => {
      if (chart && container) {
        chart.applyOptions({ width: container.clientWidth })
      }
    }
    window.addEventListener('resize', resize)

    if (window._priceInterval) clearInterval(window._priceInterval)
    window._priceInterval = setInterval(() => {
      const last = priceData[priceData.length - 1]
      const newPrice = last.close + (Math.random() - 0.5) * 100
      const newData = {
        time: Math.floor(Date.now() / 60000) * 60,
        open: last.close,
        high: Math.max(last.close, newPrice) + Math.random() * 50,
        low: Math.min(last.close, newPrice) - Math.random() * 50,
        close: newPrice
      }
      priceData.push(newData)
      if (priceData.length > 200) priceData.shift()
      if (candlestickSeries) candlestickSeries.update(newData)
      currentPrice.value = newPrice
    }, 2000)
  }).catch(() => {
    container.innerHTML = '<div style="color:#666;text-align:center;padding-top:180px;font-size:16px;">K线图加载中，请刷新重试...</div>'
  })
}

const generateMockData = (count) => {
  const data = []
  let price = 65000
  const now = Math.floor(Date.now() / 60000) * 60
  for (let i = count; i > 0; i--) {
    const change = (Math.random() - 0.5) * 200
    const open = price
    price = price + change
    data.push({
      time: (now - i * 60),
      open: open,
      high: Math.max(open, price) + Math.random() * 50,
      low: Math.min(open, price) - Math.random() * 50,
      close: price
    })
  }
  return data
}

// ========== 操作方法 ==========
const toggleSymbolList = () => {
  showSymbolList.value = !showSymbolList.value
  showLeverageList.value = false
}

const selectSymbol = (item) => {
  if (item.status === 'paused') {
    ElMessage.warning('当前币种暂停交易，请选择其他币种')
    return
  }
  currentSymbol.value = item.symbol
  showSymbolList.value = false
  setTimeout(initChart, 100)
}

const selectLeverage = (leverage) => {
  currentLeverage.value = leverage
  showLeverageList.value = false
}

const openPosition = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) { ElMessage.warning('请先登录'); return }
  if (quantity.value <= 0) { ElMessage.warning('请输入有效数量'); return }

  const currency = currencies.value.find(c => c.symbol === currentSymbol.value)
  if (currency && currency.status === 'paused') {
    ElMessage.warning('当前币种暂停交易，请选择其他币种')
    return
  }

  const margin = quantity.value * currentPrice.value / currentLeverage.value
  try {
    const res = await contractOrderApi.openOrder({
      userId: userId,
      symbol: currentSymbol.value,
      side: tradeType.value,
      quantity: quantity.value,
      entryPrice: currentPrice.value,
      leverage: currentLeverage.value,
      margin: margin
    })
    if (res.code === 200) {
      ElMessage.success(`开${tradeType.value === 'long' ? '多' : '空'}成功！`)
      await loadPositions()
    } else {
      ElMessage.error(res.message || '开仓失败')
    }
  } catch (e) {
    ElMessage.error('开仓失败，请检查网络')
  }
}

const closePosition = async (row) => {
  try {
    const res = await contractOrderApi.closeOrder(row.id)
    if (res.code === 200) {
      ElMessage.success('平仓成功！')
      await loadPositions()  // 刷新持仓列表
    } else {
      ElMessage.error(res.message || '平仓失败')
    }
  } catch (e) {
    ElMessage.error('平仓失败，请检查网络')
  }
}

const goToHistory = () => {
  router.push('/user/contract-history')
}

// ========== 生命周期 ==========
onMounted(() => {
  nextTick(() => {
    setTimeout(initChart, 500)
  })
  loadPositions()
})

onUnmounted(() => {
  if (window._priceInterval) {
    clearInterval(window._priceInterval)
    window._priceInterval = null
  }
  if (chart) {
    chart.remove()
    chart = null
  }
})
</script>

<style scoped>
.contract-page {
  padding: 16px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
  position: relative;
}

.contract-header {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  position: relative;
  flex-wrap: wrap;
}

.symbol-selector,
.leverage-selector {
  background: #1a1a2e;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  border: 1px solid #2a2a3e;
  position: relative;
  user-select: none;
}

.symbol-status {
  font-size: 12px;
}
.symbol-status.online { color: #00c853; }
.symbol-status.offline { color: #ff1744; }

.dropdown-list {
  position: absolute;
  top: 50px;
  left: 0;
  background: #1a1a2e;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  padding: 8px 0;
  min-width: 180px;
  z-index: 100;
}
.dropdown-item {
  padding: 8px 16px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.dropdown-item:hover {
  background: #2a2a3e;
}
.dropdown-status {
  font-size: 14px;
}
.dropdown-status.online { color: #00c853; }
.dropdown-status.offline { color: #ff1744; }

.chart-container {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 8px;
  margin-bottom: 16px;
}
#chart {
  width: 100%;
  height: 450px;
}

.trade-panel {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.trade-type {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}
.btn-long,
.btn-short {
  flex: 1;
  padding: 10px;
  border: 2px solid transparent;
  border-radius: 8px;
  font-weight: bold;
  cursor: pointer;
  font-size: 16px;
  background: transparent;
}
.btn-long {
  color: #00c853;
  border-color: #00c853;
}
.btn-long.active {
  background: #00c853;
  color: #fff;
}
.btn-short {
  color: #ff1744;
  border-color: #ff1744;
}
.btn-short.active {
  background: #ff1744;
  color: #fff;
}

.trade-price {
  text-align: center;
  padding: 12px 0;
  border-bottom: 1px solid #2a2a3e;
  margin-bottom: 12px;
}
.price-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}
.price-usdt {
  font-size: 12px;
  color: #666;
  margin-left: 8px;
}

.trade-input {
  margin-bottom: 12px;
}
.trade-input-number {
  width: 100%;
  padding: 8px 12px;
  background: #0d0d1a;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  margin-top: 8px;
  box-sizing: border-box;
}
.trade-input-number:focus {
  outline: none;
  border-color: #409EFF;
}

.trade-total,
.trade-margin {
  font-size: 13px;
  color: #999;
  margin-top: 8px;
}
.total-value { color: #409EFF; font-weight: bold; }
.margin-value { color: #E6A23C; font-weight: bold; }

.btn-open {
  width: 100%;
  height: 44px;
  font-size: 16px;
  font-weight: bold;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  color: #fff;
}
.btn-long-bg { background: #00c853; }
.btn-short-bg { background: #ff1744; }

.positions-section {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px;
}
.positions-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-weight: bold;
}
.btn-history {
  background: transparent;
  border: none;
  color: #409EFF;
  cursor: pointer;
  font-size: 14px;
}

.positions-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}
.positions-table th {
  text-align: left;
  padding: 8px 4px;
  color: #666;
  border-bottom: 1px solid #2a2a3e;
}
.positions-table td {
  padding: 8px 4px;
  border-bottom: 1px solid #1a1a2e;
}
.btn-close {
  background: #ff1744;
  border: none;
  border-radius: 4px;
  padding: 4px 12px;
  color: #fff;
  cursor: pointer;
}
</style>