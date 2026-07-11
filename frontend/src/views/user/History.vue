<template>
  <div class="history-page">
    <div class="history-header">
      <h2>交易记录</h2>
    </div>

    <!-- 筛选标签 -->
    <div class="filter-tabs">
      <button
          v-for="tab in tabs"
          :key="tab.value"
          class="tab-btn"
          :class="{ active: currentFilter === tab.value }"
          @click="switchFilter(tab.value)"
      >
        {{ tab.label }}
      </button>
    </div>

    <!-- 记录列表 -->
    <div class="record-list">
      <div v-if="loading" class="loading-state">
        <p>加载中...</p>
      </div>
      <div v-else-if="filteredRecords.length === 0" class="empty-state">
        <p>暂无交易记录</p>
      </div>
      <div
          v-for="record in filteredRecords"
          :key="record.id"
          class="record-item"
      >
        <div class="record-left">
          <div class="record-icon" :class="record.type">
            {{ record.type === 'RECHARGE' ? '📥' : '📤' }}
          </div>
          <div class="record-info">
            <div class="record-title">
              {{ record.type === 'RECHARGE' ? '充值' : '提现' }}
              <span class="record-coin">{{ record.currency || 'USDT' }}</span>
            </div>
            <div class="record-order">{{ record.orderNo || record.txHash || record.id }}</div>
            <div class="record-time">{{ formatTime(record.createTime) }}</div>
          </div>
        </div>
        <div class="record-right">
          <div class="record-amount" :class="record.type === 'RECHARGE' ? 'positive' : 'negative'">
            {{ record.type === 'RECHARGE' ? '+' : '-' }}{{ record.amount }}
          </div>
          <div class="record-status" :class="getStatusClass(record.status)">
            {{ getStatusText(record.status) }}
          </div>
          <button class="btn-detail" @click="showDetail(record)">详情</button>
        </div>
      </div>
    </div>

    <!-- ===== 订单详情弹窗 ===== -->
    <div v-if="showDetailModal" class="modal-overlay" @click="showDetailModal = false">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <span>{{ selectedRecord?.type === 'RECHARGE' ? '充值' : '提现' }}订单详情</span>
          <button class="modal-close" @click="showDetailModal = false">✕</button>
        </div>

        <div class="detail-body" v-if="selectedRecord">
          <!-- 币种和数量 -->
          <div class="detail-row">
            <span class="detail-label">{{ selectedRecord?.type === 'RECHARGE' ? '充值' : '提现' }}数量</span>
            <span class="detail-value amount-value" :class="selectedRecord?.type === 'RECHARGE' ? 'positive' : 'negative'">
              {{ selectedRecord?.type === 'RECHARGE' ? '+' : '-' }}{{ selectedRecord?.amount }} {{ selectedRecord?.currency || 'USDT' }}
            </span>
          </div>

          <!-- 状态 -->
          <div class="detail-row">
            <span class="detail-label">状态</span>
            <span class="detail-value status-text" :class="getStatusClass(selectedRecord?.status)">
              {{ getStatusText(selectedRecord?.status) }}
            </span>
          </div>

          <!-- 网络 -->
          <div class="detail-row">
            <span class="detail-label">网络</span>
            <span class="detail-value">{{ selectedRecord?.network || 'TRC20' }}</span>
          </div>

          <!-- 地址 -->
          <div class="detail-row">
            <span class="detail-label">{{ selectedRecord?.type === 'RECHARGE' ? '存款地址' : '提现地址' }}</span>
            <span class="detail-value address-text">{{ selectedRecord?.address || '-' }}</span>
          </div>

          <!-- 哈希值 -->
          <div class="detail-row">
            <span class="detail-label">哈希值</span>
            <span class="detail-value hash-text">{{ selectedRecord?.txHash || '-' }}</span>
          </div>

          <!-- 时间 -->
          <div class="detail-row">
            <span class="detail-label">时间</span>
            <span class="detail-value">{{ formatTime(selectedRecord?.createTime) }}</span>
          </div>

          <!-- 失败原因（仅当状态为失败或审核中时显示） -->
          <div v-if="selectedRecord?.status === 'FAILED' || selectedRecord?.status === 'PENDING'" class="detail-row error-row">
            <span class="detail-label">失败原因</span>
            <span class="detail-value error-text">{{ selectedRecord?.remark || selectedRecord?.failReason || '暂无原因' }}</span>
          </div>

          <!-- 底部按钮 -->
          <div class="detail-actions">
            <button
                v-if="selectedRecord?.status === 'FAILED'"
                class="btn-retry"
                @click="handleRetry(selectedRecord)"
            >
              重试
            </button>
            <button class="btn-close-detail" @click="showDetailModal = false">关闭</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { walletApi } from '@/api/wallet'

const userStore = useUserStore()
const loading = ref(false)

const tabs = [
  { label: '全部', value: 'all' },
  { label: '充值', value: 'RECHARGE' },
  { label: '提现', value: 'WITHDRAW' }
]

const currentFilter = ref('all')
const records = ref([])

// ===== 弹窗 =====
const showDetailModal = ref(false)
const selectedRecord = ref(null)

// 状态映射
const statusMap = {
  'SUCCESS': { text: '✅ 成功', class: 'success' },
  'PENDING': { text: '⏳ 审核中', class: 'pending' },
  'FAILED': { text: '❌ 失败', class: 'failed' },
  'PROCESSING': { text: '⏳ 处理中', class: 'pending' }
}

const getStatusText = (status) => {
  return statusMap[status]?.text || status || '未知'
}

const getStatusClass = (status) => {
  return statusMap[status]?.class || ''
}

const formatTime = (time) => {
  if (!time) return '-'
  try {
    const date = new Date(time)
    if (isNaN(date.getTime())) return time
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit'
    }).replace(/\//g, '-')
  } catch {
    return time
  }
}

// 获取交易记录
const loadTransactions = async () => {
  loading.value = true
  try {
    const userId = userStore.userId || userStore.user?.id
    if (!userId) {
      console.warn('用户未登录')
      return
    }

    const res = await walletApi.transactions(userId)
    console.log('交易记录响应:', res)

    if (res.code === 200 && res.data) {
      // 适配后端返回的数据结构
      const data = res.data
      if (Array.isArray(data)) {
        records.value = data
      } else if (data.list || data.records) {
        records.value = data.list || data.records || []
      } else {
        records.value = []
      }
    } else {
      records.value = []
    }
  } catch (error) {
    console.error('加载交易记录失败:', error)
    records.value = []
  } finally {
    loading.value = false
  }
}

// 筛选
const filteredRecords = computed(() => {
  if (currentFilter.value === 'all') {
    return records.value
  }
  return records.value.filter(r => r.type === currentFilter.value)
})

const switchFilter = (value) => {
  currentFilter.value = value
}

// 显示详情
const showDetail = (record) => {
  selectedRecord.value = record
  showDetailModal.value = true
}

// 重试
const handleRetry = async (record) => {
  try {
    // 重新提交提现请求
    const res = await walletApi.withdraw({
      userId: userStore.userId || userStore.user?.id,
      amount: record.amount,
      currency: record.currency || 'USDT',
      address: record.address,
      remark: '重试提现'
    })
    if (res.code === 200) {
      ElMessage.success('已重新提交提现申请')
      showDetailModal.value = false
      // 刷新列表
      await loadTransactions()
    } else {
      ElMessage.error(res.message || '重试失败')
    }
  } catch (error) {
    console.error('重试失败:', error)
    ElMessage.error('重试失败，请稍后再试')
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadTransactions()
})
</script>

<style scoped>
.history-page {
  padding: 20px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
}

.history-header {
  margin-bottom: 20px;
}
.history-header h2 {
  font-size: 20px;
  margin: 0;
}

/* 筛选标签 */
.filter-tabs {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
.tab-btn {
  padding: 8px 24px;
  background: transparent;
  border: 1px solid #2a2a3e;
  border-radius: 20px;
  color: #999;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}
.tab-btn:hover {
  border-color: #409EFF;
  color: #fff;
}
.tab-btn.active {
  background: #409EFF;
  border-color: #409EFF;
  color: #fff;
}

/* 记录列表 */
.record-item {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid #2a2a3e;
}

.record-left {
  display: flex;
  gap: 14px;
  align-items: center;
}

.record-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}
.record-icon.RECHARGE {
  background: rgba(0, 200, 83, 0.2);
}
.record-icon.WITHDRAW {
  background: rgba(255, 23, 68, 0.2);
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.record-title {
  font-size: 15px;
  font-weight: bold;
}
.record-coin {
  color: #409EFF;
  margin-left: 6px;
}
.record-order {
  color: #666;
  font-size: 12px;
}
.record-time {
  color: #666;
  font-size: 12px;
}

.record-right {
  text-align: right;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
}
.record-amount {
  font-size: 16px;
  font-weight: bold;
}
.record-amount.positive {
  color: #00c853;
}
.record-amount.negative {
  color: #ff1744;
}

.record-status {
  font-size: 13px;
}
.record-status.success {
  color: #00c853;
}
.record-status.pending {
  color: #E6A23C;
}
.record-status.failed {
  color: #ff1744;
}

.btn-detail {
  margin-top: 4px;
  padding: 2px 12px;
  background: transparent;
  border: 1px solid #409EFF;
  border-radius: 4px;
  color: #409EFF;
  cursor: pointer;
  font-size: 12px;
}
.btn-detail:hover {
  background: #409EFF;
  color: #fff;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
  color: #666;
}
.loading-state {
  text-align: center;
  padding: 40px 0;
  color: #999;
}

/* ===== 弹窗 ===== */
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
  max-width: 480px;
  width: 95%;
  max-height: 90vh;
  overflow-y: auto;
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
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
  gap: 14px;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 4px 0;
  border-bottom: 1px solid #2a2a3e;
}
.detail-row:last-child {
  border-bottom: none;
}
.detail-label {
  color: #999;
  font-size: 14px;
}
.detail-value {
  color: #fff;
  font-size: 14px;
  text-align: right;
  word-break: break-all;
}
.detail-value.positive {
  color: #00c853;
}
.detail-value.negative {
  color: #ff1744;
}
.detail-value.status-text.success {
  color: #00c853;
}
.detail-value.status-text.pending {
  color: #E6A23C;
}
.detail-value.status-text.failed {
  color: #ff1744;
}
.address-text {
  font-size: 12px;
  color: #409EFF;
}
.hash-text {
  font-size: 12px;
  color: #666;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
}
.error-row .detail-value {
  color: #ff1744;
  font-size: 13px;
}

.detail-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #2a2a3e;
}
.btn-retry {
  padding: 8px 32px;
  background: #E6A23C;
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}
.btn-retry:hover {
  background: #f0c78a;
}
.btn-close-detail {
  padding: 8px 32px;
  background: #2a2a3e;
  border: none;
  border-radius: 8px;
  color: #999;
  cursor: pointer;
  font-size: 14px;
}
.btn-close-detail:hover {
  background: #3a3a4e;
  color: #fff;
}
</style>