<template>
  <div class="contract-history-page">
    <!-- ===== 左上角返回按钮 ===== -->
    <div class="page-header">
      <button class="btn-back" @click="goBack">← 返回</button>
      <h2>📜 合约历史交易记录</h2>
    </div>

    <!-- ===== 统计信息 ===== -->
    <div class="stats-bar">
      <div class="stat-item">
        <span class="stat-label">总交易</span>
        <span class="stat-value">{{ orders.length }}</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">总盈亏</span>
        <span class="stat-value" :class="totalPnl >= 0 ? 'up' : 'down'">
          {{ totalPnl >= 0 ? '+' : '' }}{{ totalPnl.toFixed(2) }} USDT
        </span>
      </div>
      <div class="stat-item">
        <span class="stat-label">胜率</span>
        <span class="stat-value">{{ winRate.toFixed(1) }}%</span>
      </div>
    </div>

    <!-- ===== 历史列表 ===== -->
    <div class="history-list">
      <div
          v-for="order in orders"
          :key="order.id"
          class="history-item"
      >
        <div class="history-row">
          <!-- 左侧：开多/开空 -->
          <div class="history-side" :class="order.side">
            {{ order.side === 'long' ? '开多' : '开空' }}
          </div>
          <!-- 中间：盈亏 -->
          <div class="history-pnl" :class="(order.pnl || 0) >= 0 ? 'up' : 'down'">
            {{ (order.pnl || 0) >= 0 ? '+' : '' }}{{ (order.pnl || 0).toFixed(2) }} USDT
          </div>
          <!-- 右侧：详情按钮 -->
          <button class="btn-detail" @click="showDetail(order)">详情 →</button>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="orders.length === 0" class="empty-state">
        <p>暂无历史交易记录</p>
      </div>
    </div>

    <!-- ===== 详情弹窗 ===== -->
    <div v-if="showDetailModal" class="modal-overlay" @click="showDetailModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <span>订单详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>
        <div class="detail-body">
          <div class="detail-row">
            <span class="detail-label">方向</span>
            <span class="detail-value" :class="detailOrder.side">
              {{ detailOrder.side === 'long' ? '开多' : '开空' }}
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">盈亏</span>
            <span class="detail-value" :class="(detailOrder.pnl || 0) >= 0 ? 'up' : 'down'">
              {{ (detailOrder.pnl || 0) >= 0 ? '+' : '' }}{{ (detailOrder.pnl || 0).toFixed(2) }} USDT
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">涨跌%</span>
            <span class="detail-value" :class="(detailOrder.changePercent || 0) >= 0 ? 'up' : 'down'">
              {{ (detailOrder.changePercent || 0) >= 0 ? '+' : '' }}{{ (detailOrder.changePercent || 0).toFixed(2) }}%
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">币种</span>
            <span class="detail-value">{{ detailOrder.symbol }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">资本</span>
            <span class="detail-value">{{ (detailOrder.margin || 0).toFixed(2) }} USDT</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">合约数量</span>
            <span class="detail-value">{{ detailOrder.quantity }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">利润</span>
            <span class="detail-value" :class="(detailOrder.pnl || 0) >= 0 ? 'up' : 'down'">
              {{ (detailOrder.pnl || 0) >= 0 ? '+' : '' }}{{ (detailOrder.pnl || 0).toFixed(2) }} USDT
            </span>
          </div>
          <div class="detail-row">
            <span class="detail-label">开仓价格</span>
            <span class="detail-value">{{ detailOrder.entryPrice }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">平仓价格</span>
            <span class="detail-value">{{ detailOrder.exitPrice || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">持仓时间</span>
            <span class="detail-value">{{ calculateDuration(detailOrder) }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">平仓日期</span>
            <span class="detail-value">{{ detailOrder.exitTime || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">订单编号</span>
            <span class="detail-value order-id">{{ detailOrder.orderNo || '-' }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// ===== 状态 =====
const orders = ref([])
const showDetailModal = ref(false)
const detailOrder = ref({})

// ===== API 调用 =====
const contractOrderApi = {
  getHistory(userId) {
    return fetch(`/api/contract-order/history/${userId}`, {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    }).then(res => res.json())
  }
}

// ===== 计算属性 =====
const totalPnl = computed(() => {
  return orders.value.reduce((sum, o) => sum + (o.pnl || 0), 0)
})

const winRate = computed(() => {
  const total = orders.value.length
  if (total === 0) return 0
  const wins = orders.value.filter(o => (o.pnl || 0) > 0).length
  return (wins / total) * 100
})

// ===== 计算持仓时间 =====
const calculateDuration = (order) => {
  if (!order.createTime || !order.exitTime) return '-'
  const start = new Date(order.createTime)
  const end = new Date(order.exitTime)
  const diffMs = end - start
  if (diffMs < 0) return '-'

  const diffSec = Math.floor(diffMs / 1000)
  const hours = Math.floor(diffSec / 3600)
  const minutes = Math.floor((diffSec % 3600) / 60)
  const seconds = diffSec % 60

  if (hours > 0) {
    return `${hours}时${minutes}分${seconds}秒`
  } else if (minutes > 0) {
    return `${minutes}分${seconds}秒`
  } else {
    return `${seconds}秒`
  }
}

// ===== 加载数据 =====
const loadHistory = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) {
    console.warn('用户未登录')
    return
  }

  try {
    const res = await contractOrderApi.getHistory(userId)
    if (res.code === 200) {
      orders.value = res.data || []
    } else {
      ElMessage.error(res.message || '加载历史订单失败')
    }
  } catch (e) {
    console.error('加载历史订单失败', e)
    ElMessage.error('加载历史订单失败')
  }
}

// ===== 方法 =====
const goBack = () => {
  router.push('/user/contracts')
}

const showDetail = (order) => {
  detailOrder.value = order
  showDetailModal.value = true
}

// ===== 生命周期 =====
onMounted(() => {
  loadHistory()
})
</script>

<style scoped>
.contract-history-page {
  padding: 20px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.btn-back {
  background: transparent;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  padding: 8px 16px;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}
.btn-back:hover {
  border-color: #409EFF;
}
.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.stats-bar {
  display: flex;
  gap: 32px;
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px 24px;
  margin-bottom: 20px;
}
.stat-item {
  display: flex;
  flex-direction: column;
}
.stat-label {
  font-size: 12px;
  color: #666;
}
.stat-value {
  font-size: 18px;
  font-weight: bold;
}
.stat-value.up { color: #00c853; }
.stat-value.down { color: #ff1744; }

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.history-item {
  background: #1a1a2e;
  border-radius: 10px;
  padding: 14px 18px;
  border: 1px solid #2a2a3e;
  transition: border-color 0.2s;
}
.history-item:hover {
  border-color: #409EFF;
}
.history-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.history-side {
  padding: 4px 16px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: bold;
  min-width: 60px;
  text-align: center;
}
.history-side.long {
  color: #00c853;
  background: rgba(0, 200, 83, 0.15);
}
.history-side.short {
  color: #ff1744;
  background: rgba(255, 23, 68, 0.15);
}
.history-pnl {
  font-size: 16px;
  font-weight: bold;
  min-width: 120px;
  text-align: center;
}
.history-pnl.up { color: #00c853; }
.history-pnl.down { color: #ff1744; }
.btn-detail {
  background: transparent;
  border: none;
  color: #409EFF;
  cursor: pointer;
  font-size: 14px;
  padding: 4px 12px;
}
.btn-detail:hover {
  text-decoration: underline;
}
.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #666;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0,0,0,0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.modal-content {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 24px;
  max-width: 400px;
  width: 95%;
  max-height: 80vh;
  overflow-y: auto;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: bold;
  font-size: 18px;
}
.modal-close {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 24px;
  cursor: pointer;
}
.detail-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid #2a2a3e;
}
.detail-label {
  color: #999;
  font-size: 13px;
}
.detail-value {
  font-size: 13px;
  font-weight: bold;
}
.detail-value.long { color: #00c853; }
.detail-value.short { color: #ff1744; }
.detail-value.up { color: #00c853; }
.detail-value.down { color: #ff1744; }
.detail-value.order-id {
  font-size: 11px;
  color: #999;
  font-weight: normal;
}
</style>