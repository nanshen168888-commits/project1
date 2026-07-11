<template>
  <div class="price-ticker">
    <div v-for="item in prices" :key="item.symbol" class="price-item">
      <span class="symbol">{{ item.symbol }}</span>
      <span class="price" :class="{ up: item.change >= 0, down: item.change < 0 }">
        ${{ item.price }}
      </span>
      <span class="change" :class="{ up: item.change >= 0, down: item.change < 0 }">
        {{ item.change >= 0 ? '+' : '' }}{{ item.change }}%
      </span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { wsClient } from '@/utils/websocket'

const prices = ref([
  { symbol: 'BTC', price: 65000.00, change: 2.5 },
  { symbol: 'ETH', price: 3500.00, change: -1.2 },
  { symbol: 'XRP', price: 0.60, change: 0.8 }
])

const handlePriceUpdate = (data) => {
  if (data.type === 'price') {
    const priceData = data.data
    Object.keys(priceData).forEach(symbol => {
      if (symbol !== 'timestamp') {
        const item = prices.value.find(p => p.symbol === symbol)
        if (item) {
          const oldPrice = item.price
          item.price = priceData[symbol]
          item.change = ((item.price - oldPrice) / oldPrice * 100)
        }
      }
    })
  }
}

onMounted(() => {
  wsClient.on('message', handlePriceUpdate)
  wsClient.connect()
})

onUnmounted(() => {
  wsClient.off('message', handlePriceUpdate)
})
</script>

<style scoped>
.price-ticker {
  display: flex;
  gap: 30px;
  padding: 10px 20px;
  background: #1a1a2e;
  border-radius: 8px;
}
.price-item {
  display: flex;
  gap: 12px;
  align-items: center;
}
.symbol {
  color: #fff;
  font-weight: bold;
  font-size: 14px;
}
.price {
  font-weight: bold;
  font-size: 14px;
}
.price.up, .change.up {
  color: #00c853;
}
.price.down, .change.down {
  color: #ff1744;
}
.change {
  font-size: 12px;
}
</style>