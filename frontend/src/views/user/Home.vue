<template>
  <div class="home-page">
    <!-- ===== 顶部深蓝色Logo区域 ===== -->
    <div class="header-area">
      <div class="header-content">
        <div class="logo-section">
          <h1>数字资产平台</h1>
        </div>
        <div class="user-section">
          <!-- 未登录：显示注册按钮 -->
          <template v-if="!isLoggedIn">
            <button class="btn-register" @click="goRegister">立即注册</button>
          </template>
          <!-- 已登录：显示余额和盈亏 -->
          <template v-else>
            <div class="balance-display">
              <span class="balance-label">余额</span>
              <span class="balance-amount">${{ balance.toFixed(2) }}</span>
            </div>
            <div class="pnl-display" :class="pnl >= 0 ? 'up' : 'down'">
              {{ pnl >= 0 ? '+' : '' }}{{ pnl.toFixed(2) }}%
            </div>
          </template>
        </div>
      </div>
    </div>

    <!-- ===== 功能入口 ===== -->
    <div class="feature-grid">
      <div class="feature-item" @click="goLoan">
        <div class="feature-icon">💰</div>
        <span class="feature-name">借款</span>
        <span class="feature-hint">需5万USDT</span>
      </div>
      <div class="feature-item" @click="goMiner">
        <div class="feature-icon">⛏️</div>
        <span class="feature-name">智能矿机</span>
      </div>
    </div>

    <!-- ===== 热门币种 ===== -->
    <div class="hot-section">
      <h3>🔥 热门币种</h3>
      <div class="currency-grid">
        <div v-for="item in hotCurrencies" :key="item.symbol" class="currency-card">
          <div class="currency-header">
            <span class="currency-symbol">{{ item.symbol }}</span>
            <span class="currency-name">{{ item.name }}</span>
          </div>
          <div class="currency-price">${{ item.price.toFixed(2) }}</div>
          <div class="currency-change" :class="item.change24h >= 0 ? 'up' : 'down'">
            {{ item.change24h >= 0 ? '+' : '' }}{{ item.change24h.toFixed(2) }}%
          </div>
        </div>
      </div>
      <div class="disclaimer">币种仅供参考，不可买卖</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const isLoggedIn = computed(() => !!userStore.token)
const balance = ref(52340.50)
const pnl = ref(5.32)

const hotCurrencies = ref([
  { symbol: 'BTC', name: 'Bitcoin', price: 65234.50, change24h: 2.35 },
  { symbol: 'ETH', name: 'Ethereum', price: 3520.80, change24h: -1.20 },
  { symbol: 'XRP', name: 'Ripple', price: 0.6120, change24h: 0.85 }
])

const goRegister = () => router.push('/user/register')
const goLoan = () => router.push('/user/loan')
const goMiner = () => router.push('/user/miner')
</script>

<style scoped>
.home-page { background: #f5f7fa; min-height: 100vh; }

/* ===== 顶部深蓝色区域 ===== */
.header-area {
  background: #0a1628;
  padding: 20px;
  border-radius: 0 0 20px 20px;
}
.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo-section h1 {
  color: #fff;
  font-size: 20px;
  margin: 0;
}

/* 未登录 - 注册按钮 */
.btn-register {
  background: #409EFF;
  color: #fff;
  border: none;
  padding: 8px 24px;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
}

/* 已登录 - 余额/盈亏 */
.balance-display {
  color: #fff;
  text-align: right;
}
.balance-label {
  font-size: 12px;
  opacity: 0.7;
  display: block;
}
.balance-amount {
  font-size: 20px;
  font-weight: bold;
}
.pnl-display {
  font-size: 14px;
  font-weight: bold;
  margin-top: 2px;
}
.pnl-display.up { color: #00c853; }
.pnl-display.down { color: #ff1744; }

/* ===== 功能入口 ===== */
.feature-grid {
  display: flex;
  gap: 16px;
  padding: 16px 20px;
  background: #fff;
  margin: -10px 16px 16px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
.feature-item {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  cursor: pointer;
}
.feature-icon { font-size: 28px; }
.feature-name {
  display: block;
  font-size: 14px;
  font-weight: bold;
  margin-top: 4px;
}
.feature-hint {
  font-size: 10px;
  color: #999;
}

/* ===== 热门币种 ===== */
.hot-section {
  padding: 0 16px 20px;
}
.hot-section h3 {
  font-size: 16px;
  margin: 16px 0 12px;
}
.currency-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}
.currency-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.currency-symbol {
  font-weight: bold;
  font-size: 16px;
}
.currency-name {
  font-size: 12px;
  color: #999;
  margin-left: 6px;
}
.currency-price {
  font-size: 18px;
  font-weight: bold;
  margin: 8px 0 4px;
}
.currency-change {
  font-size: 14px;
  font-weight: bold;
}
.currency-change.up { color: #00c853; }
.currency-change.down { color: #ff1744; }
.disclaimer {
  text-align: center;
  font-size: 12px;
  color: #999;
  margin-top: 12px;
}
</style>