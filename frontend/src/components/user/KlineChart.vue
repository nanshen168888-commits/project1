<template>
  <div class="kline-container">
    <div id="tradingview-widget" ref="container"></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'

const container = ref(null)
let widget = null

const props = defineProps({
  symbol: {
    type: String,
    default: 'BTCUSDT'
  },
  interval: {
    type: String,
    default: '1'
  }
})

const loadTradingView = () => {
  if (!container.value) return

  // 清除旧 widget
  if (widget) {
    widget.remove()
    widget = null
  }

  // 动态加载 TradingView 脚本
  if (!document.getElementById('tradingview-script')) {
    const script = document.createElement('script')
    script.id = 'tradingview-script'
    script.src = 'https://s3.tradingview.com/tv.js'
    script.async = true
    script.onload = initWidget
    document.head.appendChild(script)
  } else {
    initWidget()
  }
}

const initWidget = () => {
  if (!window.TradingView) return

  widget = new window.TradingView.widget({
    container: container.value,
    width: '100%',
    height: '100%',
    symbol: props.symbol,
    interval: props.interval,
    timezone: 'Asia/Shanghai',
    theme: 'dark',
    style: '1',
    locale: 'zh',
    toolbar_bg: '#1a1a2e',
    enable_publishing: false,
    allow_symbol_change: true,
    save_image: false,
    hide_side_toolbar: false,
    studies: ['RSI', 'MACD']
  })
}

onMounted(() => {
  loadTradingView()
})

watch(() => props.symbol, () => {
  loadTradingView()
})

watch(() => props.interval, () => {
  loadTradingView()
})
</script>

<style scoped>
.kline-container {
  width: 100%;
  height: 500px;
  background: #1a1a2e;
  border-radius: 8px;
  overflow: hidden;
}
#tradingview-widget {
  width: 100%;
  height: 100%;
}
</style>