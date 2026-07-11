<template>
  <div class="market-page">
    <!-- ===== 页面标题 ===== -->
    <div class="page-header">
      <h2>📊 24小时热门市场</h2>
      <p class="subtitle">币种仅供参考，不可买卖</p>
    </div>

    <!-- ===== 搜索栏 ===== -->
    <div class="search-bar">
      <input
          type="text"
          v-model="searchKeyword"
          placeholder="搜索币种..."
          class="search-input"
          @input="filterMarkets"
      />
    </div>

    <!-- ===== 市场列表 ===== -->
    <div class="market-list">
      <div
          v-for="item in filteredMarkets"
          :key="item.symbol"
          class="market-item"
      >
        <div class="market-info">
          <div class="market-left">
            <div class="market-icon">
              <img :src="item.icon" :alt="item.symbol" v-if="item.icon" />
              <span v-else class="icon-placeholder">{{ item.symbol.charAt(0) }}</span>
            </div>
            <div class="market-details">
              <div class="market-symbol">{{ item.symbol }}</div>
              <div class="market-name">{{ item.name }}</div>
            </div>
          </div>
          <div class="market-right">
            <div class="market-price">${{ item.price.toFixed(2) }}</div>
            <div class="market-change" :class="item.change24h >= 0 ? 'up' : 'down'">
              {{ item.change24h >= 0 ? '+' : '' }}{{ item.change24h.toFixed(2) }}%
            </div>
          </div>
        </div>
        <div class="market-stats">
          <div class="stat-item">
            <span class="stat-label">24h 高</span>
            <span class="stat-value">${{ item.high24h.toFixed(2) }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">24h 低</span>
            <span class="stat-value">${{ item.low24h.toFixed(2) }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">24h 量</span>
            <span class="stat-value">{{ formatVolume(item.volume24h) }}</span>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="filteredMarkets.length === 0" class="empty-state">
        <p>未找到匹配的币种</p>
      </div>
    </div>

    <!-- ===== 底部提示 ===== -->
    <div class="footer-tip">
      <span>📌 数据仅供参考，不构成投资建议</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'

// ========== 状态 ==========
const searchKeyword = ref('')

// ========== 市场数据 ==========
const markets = ref([
  {
    symbol: 'BTC',
    name: 'Bitcoin',
    price: 65234.50,
    change24h: 2.35,
    high24h: 65800.00,
    low24h: 64500.00,
    volume24h: 1234567890,
    icon: 'https://cryptologos.cc/logos/bitcoin-btc-logo.png'
  },
  {
    symbol: 'ETH',
    name: 'Ethereum',
    price: 3520.80,
    change24h: -1.20,
    high24h: 3580.00,
    low24h: 3480.00,
    volume24h: 567890123,
    icon: 'https://cryptologos.cc/logos/ethereum-eth-logo.png'
  },
  {
    symbol: 'XRP',
    name: 'Ripple',
    price: 0.6120,
    change24h: 0.85,
    high24h: 0.6250,
    low24h: 0.5980,
    volume24h: 234567890,
    icon: 'https://cryptologos.cc/logos/xrp-xrp-logo.png'
  },
  {
    symbol: 'SOL',
    name: 'Solana',
    price: 145.30,
    change24h: 3.45,
    high24h: 148.00,
    low24h: 138.00,
    volume24h: 345678901,
    icon: 'https://cryptologos.cc/logos/solana-sol-logo.png'
  },
  {
    symbol: 'ADA',
    name: 'Cardano',
    price: 0.4520,
    change24h: -0.45,
    high24h: 0.4600,
    low24h: 0.4450,
    volume24h: 123456789,
    icon: 'https://cryptologos.cc/logos/cardano-ada-logo.png'
  },
  {
    symbol: 'DOT',
    name: 'Polkadot',
    price: 6.85,
    change24h: 1.25,
    high24h: 6.95,
    low24h: 6.70,
    volume24h: 98765432,
    icon: 'https://cryptologos.cc/logos/polkadot-new-dot-logo.png'
  }
])

// ========== 计算属性 ==========
const filteredMarkets = computed(() => {
  if (!searchKeyword.value) return markets.value
  const keyword = searchKeyword.value.toLowerCase()
  return markets.value.filter(item =>
      item.symbol.toLowerCase().includes(keyword) ||
      item.name.toLowerCase().includes(keyword)
  )
})

// ========== 方法 ==========
const formatVolume = (volume) => {
  if (volume >= 1e9) {
    return (volume / 1e9).toFixed(2) + 'B'
  } else if (volume >= 1e6) {
    return (volume / 1e6).toFixed(2) + 'M'
  } else if (volume >= 1e3) {
    return (volume / 1e3).toFixed(2) + 'K'
  }
  return volume.toString()
}

// ========== 模拟实时更新 ==========
const updatePrices = () => {
  markets.value = markets.value.map(item => {
    const change = (Math.random() - 0.5) * 0.5
    const newPrice = item.price * (1 + change / 100)
    return {
      ...item,
      price: Math.max(newPrice, 0.01),
      change24h: item.change24h + (Math.random() - 0.5) * 0.1
    }
  })
}

onMounted(() => {
  // 每10秒更新一次价格
  const interval = setInterval(updatePrices, 10000)
  // 清理
  return () => clearInterval(interval)
})
</script>

<style scoped>
.market-page {
  padding: 20px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
}

.page-header {
  margin-bottom: 24px;
}
.page-header h2 {
  font-size: 24px;
  margin: 0 0 8px 0;
}
.subtitle {
  color: #666;
  font-size: 14px;
  margin: 0;
}

.search-bar {
  margin-bottom: 20px;
}
.search-input {
  width: 100%;
  padding: 12px 16px;
  background: #1a1a2e;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  box-sizing: border-box;
}
.search-input:focus {
  outline: none;
  border-color: #409EFF;
}
.search-input::placeholder {
  color: #666;
}

.market-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.market-item {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #2a2a3e;
  transition: border-color 0.2s;
}
.market-item:hover {
  border-color: #409EFF;
}

.market-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.market-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.market-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #2a2a3e;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.market-icon img {
  width: 32px;
  height: 32px;
  object-fit: contain;
}
.icon-placeholder {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}
.market-symbol {
  font-size: 16px;
  font-weight: bold;
}
.market-name {
  font-size: 12px;
  color: #666;
}
.market-right {
  text-align: right;
}
.market-price {
  font-size: 16px;
  font-weight: bold;
}
.market-change {
  font-size: 14px;
  font-weight: bold;
}
.market-change.up {
  color: #00c853;
}
.market-change.down {
  color: #ff1744;
}

.market-stats {
  display: flex;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid #2a2a3e;
}
.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.stat-label {
  font-size: 11px;
  color: #666;
}
.stat-value {
  font-size: 13px;
  color: #d1d4dc;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #666;
}

.footer-tip {
  text-align: center;
  padding: 20px 0;
  color: #444;
  font-size: 13px;
}
</style>