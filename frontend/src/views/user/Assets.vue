<template>
  <div class="assets-page">
    <!-- ===== 资产总览 ===== -->
    <div class="assets-overview">
      <div class="balance-section">
        <div class="balance-label">总资产</div>
        <div class="balance-amount">
          <span class="currency-symbol">{{ currencySymbol }}</span>
          <span class="amount">{{ totalBalance.toFixed(2) }}</span>
        </div>
        <div class="balance-change" :class="profitLoss >= 0 ? 'up' : 'down'">
          {{ profitLoss >= 0 ? '+' : '' }}{{ profitLoss.toFixed(2) }}%
        </div>
        <div class="balance-actions">
          <button class="btn-action" @click="showRecharge = true">充值</button>
          <button class="btn-action btn-withdraw" @click="showWithdraw = true">提现</button>
          <button class="btn-action btn-exchange" @click="showExchange = true">兑换</button>
        </div>
        <div v-if="!isLoggedIn" class="login-prompt">
          <button class="btn-login" @click="showLoginModal = true">登录</button>
        </div>
      </div>
    </div>

    <!-- ===== 持有币种 ===== -->
    <div class="holdings-section">
      <div class="section-header">
        <h3>持有币种</h3>
        <button class="btn-refresh" @click="refreshHoldings">刷新</button>
      </div>
      <div class="holding-list">
        <div v-for="item in holdings" :key="item.symbol" class="holding-item">
          <div class="holding-left">
            <span class="holding-symbol">{{ item.symbol }}</span>
            <span class="holding-name">{{ item.name }}</span>
          </div>
          <div class="holding-right">
            <div class="holding-amount">{{ item.amount.toFixed(4) }}</div>
            <div class="holding-price">${{ item.price.toFixed(2) }}</div>
            <div class="holding-pnl" :class="item.pnl >= 0 ? 'up' : 'down'">
              {{ item.pnl >= 0 ? '+' : '' }}{{ item.pnl.toFixed(2) }}%
            </div>
            <div class="holding-actions">
              <button class="btn-small btn-redeem" @click="handleRedeem(item)">撤回</button>
              <button class="btn-small btn-exchange-sm" @click="openExchange(item)">兑换</button>
            </div>
          </div>
        </div>
        <div v-if="holdings.length === 0" class="empty-state">
          <p>暂无持有资产</p>
        </div>
      </div>
    </div>

    <!-- ===== 安全中心 ===== -->
    <div class="security-section">
      <div class="section-header">
        <h3>🔐 安全中心</h3>
        <button class="btn-security" @click="showSecurity = !showSecurity">
          {{ showSecurity ? '收起' : '展开' }}
        </button>
      </div>
      <div v-if="showSecurity" class="security-list">
        <div class="security-item">
          <div class="security-left">
            <span class="security-label">用户姓名</span>
            <span class="security-status" :class="userInfo?.verified ? 'verified' : 'unverified'">
              {{ userInfo?.verified ? '已认证' : '未认证' }}
            </span>
          </div>
          <button class="btn-security-action" @click="handleVerify">
            {{ userInfo?.verified ? '更改身份信息' : '立即认证' }}
          </button>
        </div>
        <div class="security-item">
          <div class="security-left">
            <span class="security-label">邮箱</span>
            <span class="security-status verified">{{ userInfo?.email || '未绑定' }}</span>
          </div>
          <button class="btn-security-action" @click="handleBindEmail">绑定/更改</button>
        </div>
        <div class="security-item">
          <div class="security-left">
            <span class="security-label">登录密码</span>
            <span class="security-status">••••••••</span>
          </div>
          <button class="btn-security-action" @click="handleChangePassword">修改</button>
        </div>
        <div class="security-item">
          <div class="security-left">
            <span class="security-label">资金密码</span>
            <span class="security-status">未设置</span>
          </div>
          <button class="btn-security-action" @click="handleSetFundPassword">设置</button>
        </div>
      </div>
    </div>

    <!-- ===== 登录弹窗 ===== -->
    <div v-if="showLoginModal" class="modal-overlay" @click="showLoginModal = false">
      <div class="modal-content login-modal" @click.stop>
        <div class="modal-header">
          <span>登录</span>
          <button class="modal-close" @click="showLoginModal = false">✕</button>
        </div>
        <input type="text" v-model="loginForm.username" placeholder="用户名" class="modal-input" />
        <input type="password" v-model="loginForm.password" placeholder="密码" class="modal-input" />
        <button class="btn-login-submit" @click="handleLogin">登录</button>
      </div>
    </div>

    <!-- ===== 充值弹窗 ===== -->
    <div v-if="showRecharge" class="modal-overlay" @click="showRecharge = false">
      <div class="modal-content recharge-modal" @click.stop>
        <div class="modal-header">
          <span>充值</span>
          <button class="modal-close" @click="showRecharge = false">✕</button>
        </div>

        <!-- 币种选择 -->
        <div class="recharge-field">
          <label class="field-label">选择币种</label>
          <div class="coin-selector">
            <div
                v-for="coin in rechargeCoins"
                :key="coin.symbol"
                class="coin-option"
                :class="{ active: rechargeForm.coin === coin.symbol }"
                @click="rechargeForm.coin = coin.symbol"
            >
              <span class="coin-symbol">{{ coin.symbol }}</span>
              <span class="coin-name">{{ coin.name }}</span>
            </div>
          </div>
        </div>

        <!-- 网络类型 -->
        <div class="recharge-field">
          <label class="field-label">网络类型</label>
          <div class="network-selector">
            <div
                v-for="network in getNetworks()"
                :key="network"
                class="network-option"
                :class="{ active: rechargeForm.network === network }"
                @click="rechargeForm.network = network"
            >
              {{ network }}
            </div>
          </div>
        </div>

        <!-- 充值地址 -->
        <div class="recharge-field">
          <label class="field-label">充值地址</label>
          <div class="address-wrapper">
            <input
                type="text"
                :value="rechargeAddress"
                readonly
                class="address-input"
            />
            <button class="btn-copy" @click="copyAddress">
              <svg viewBox="0 0 24 24" width="18" height="18" fill="currentColor">
                <path d="M16 1H4c-1.1 0-2 .9-2 2v14h2V3h12V1zm3 4H8c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V7c0-1.1-.9-2-2-2zm0 16H8V7h11v14z"/>
              </svg>
              复制
            </button>
          </div>
        </div>

        <!-- 充值数量 -->
        <div class="recharge-field">
          <label class="field-label">充值数量</label>
          <input
              type="number"
              v-model="rechargeForm.amount"
              placeholder="请输入充值数量"
              class="modal-input"
              min="0"
              step="0.01"
          />
        </div>

        <!-- 充值信息 -->
        <div class="recharge-info-box">
          <div class="info-row">
            <span class="info-label">最小充值</span>
            <span class="info-value">{{ minRecharge }} {{ rechargeForm.coin }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">到账确认数</span>
            <span class="info-value">3 次确认</span>
          </div>
          <div class="info-row">
            <span class="info-label">预计到账时间</span>
            <span class="info-value">约 5-30 分钟</span>
          </div>
          <div class="info-row">
            <span class="info-label">手续费</span>
            <span class="info-value">{{ rechargeFee }} {{ rechargeForm.coin }}</span>
          </div>
        </div>

        <!-- 提交按钮 -->
        <button class="btn-submit" @click="handleRecharge" :disabled="!canRecharge">
          提交充值
        </button>

        <!-- 温馨提示 -->
        <div class="recharge-tip">
          <span class="tip-icon">⚠️</span>
          <span class="tip-text">请勿向该地址充值非 {{ rechargeForm.coin }} 资产，否则将无法找回</span>
        </div>
      </div>
    </div>

    <!-- ===== 提现弹窗 ===== -->
    <div v-if="showWithdraw" class="modal-overlay" @click="showWithdraw = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <span>提现</span>
          <button class="modal-close" @click="showWithdraw = false">✕</button>
        </div>
        <input
            type="text"
            v-model="withdrawForm.address"
            placeholder="提现地址"
            class="modal-input"
        />
        <input
            type="number"
            v-model="withdrawForm.amount"
            placeholder="数量"
            class="modal-input"
        />
        <button class="btn-submit" @click="handleWithdraw">提交提现</button>
      </div>
    </div>

    <!-- ===== 兑换弹窗 ===== -->
    <div v-if="showExchange" class="modal-overlay" @click="showExchange = false">
      <div class="modal-content exchange-modal" @click.stop>
        <div class="modal-header">
          <span>兑换</span>
          <button class="modal-close" @click="showExchange = false">✕</button>
        </div>
        <div class="exchange-row">
          <select v-model="exchangeFrom" class="modal-select">
            <option v-for="item in holdings" :key="item.symbol" :value="item.symbol">
              {{ item.symbol }}
            </option>
          </select>
          <button class="btn-swap" @click="swapCurrencies">⇅</button>
          <select v-model="exchangeTo" class="modal-select">
            <option v-for="item in holdings" :key="item.symbol" :value="item.symbol">
              {{ item.symbol }}
            </option>
          </select>
        </div>
        <input type="number" v-model="exchangeAmount" placeholder="输入数量" class="modal-input" />
        <div class="exchange-rate">
          预计获得：<span class="rate-value">{{ exchangeResult.toFixed(4) }}</span> {{ exchangeTo }}
        </div>
        <button class="btn-submit" @click="handleExchange">确认兑换</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useTransactionStore } from '@/stores/transaction'

const userStore = useUserStore()
const transactionStore = useTransactionStore()
const isLoggedIn = computed(() => !!userStore.token)

// ===== 状态 =====
const showLoginModal = ref(false)
const showRecharge = ref(false)
const showWithdraw = ref(false)
const showExchange = ref(false)
const showSecurity = ref(false)
const currencySymbol = ref('$')

const loginForm = ref({ username: '', password: '' })

// ===== 用户信息 =====
const userInfo = ref({
  verified: false,
  email: 'user@example.com'
})

// ===== 资产数据 =====
const totalBalance = ref(15320.50)
const profitLoss = ref(5.32)

const holdings = ref([
  { symbol: 'BTC', name: 'Bitcoin', amount: 0.05, price: 65234.50, pnl: 12.5 },
  { symbol: 'ETH', name: 'Ethereum', amount: 1.2, price: 3520.80, pnl: -3.2 },
  { symbol: 'USDT', name: 'Tether', amount: 5000, price: 1.00, pnl: 0 }
])

// ===== 充值相关 =====
const rechargeCoins = [
  { symbol: 'USDT', name: 'Tether' },
  { symbol: 'BTC', name: 'Bitcoin' },
  { symbol: 'ETH', name: 'Ethereum' },
  { symbol: 'XRP', name: 'Ripple' }
]

const rechargeForm = ref({
  coin: 'USDT',
  network: 'TRC20',
  amount: 0
})

const rechargeAddress = computed(() => {
  const addresses = {
    USDT: {
      TRC20: 'TJqgsD2VnaTWSY62XBLTa8b9N5YizcPfCm',
      ERC20: '0x1234567890abcdef1234567890abcdef12345678',
      BEP20: '0x87654321abcdef1234567890abcdef1234567890'
    },
    BTC: {
      Bitcoin: '1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa'
    },
    ETH: {
      ERC20: '0x1234567890abcdef1234567890abcdef12345678'
    },
    XRP: {
      XRPL: 'rHb9CJAWyB4rj91VRWn96DkukG4bwdtyTh'
    }
  }
  return addresses[rechargeForm.value.coin]?.[rechargeForm.value.network] || '请选择正确的网络'
})

const minRecharge = computed(() => {
  const min = { USDT: 10, BTC: 0.001, ETH: 0.01, XRP: 10 }
  return min[rechargeForm.value.coin] || 1
})

const rechargeFee = computed(() => {
  const fee = { USDT: 0.5, BTC: 0.0001, ETH: 0.001, XRP: 0.1 }
  return fee[rechargeForm.value.coin] || 0
})

const canRecharge = computed(() => {
  return rechargeForm.value.amount > 0 && rechargeForm.value.coin && rechargeForm.value.network
})

const getNetworks = () => {
  const networks = {
    USDT: ['TRC20', 'ERC20', 'BEP20'],
    BTC: ['Bitcoin'],
    ETH: ['ERC20'],
    XRP: ['XRPL']
  }
  return networks[rechargeForm.value.coin] || ['Mainnet']
}

const copyAddress = async () => {
  try {
    await navigator.clipboard.writeText(rechargeAddress.value)
    ElMessage.success('充值地址已复制')
  } catch (error) {
    const input = document.createElement('input')
    input.value = rechargeAddress.value
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('充值地址已复制')
  }
}

const handleRecharge = async () => {
  if (!canRecharge.value) {
    ElMessage.warning('请输入充值数量')
    return
  }

  const loading = ElLoading.service({
    lock: true,
    text: '充值申请处理中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    await new Promise(resolve => setTimeout(resolve, 1500))

    // 生成订单号
    const now = new Date()
    const orderNo = `DEP${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}${String(Date.now()).slice(-6)}`

    console.log('=== 准备添加充值记录 ===')
    console.log('金额:', rechargeForm.value.amount)
    console.log('币种:', rechargeForm.value.coin)
    console.log('订单号:', orderNo)

    // ✅ 添加到交易记录 store
    transactionStore.addRechargeRecord(
        rechargeForm.value.amount,
        rechargeForm.value.coin,
        orderNo,
        'success'
    )

    // 打印当前所有记录
    console.log('=== 当前所有交易记录 ===', transactionStore.getRecords())

    // 更新余额
    const coinIndex = holdings.value.findIndex(h => h.symbol === rechargeForm.value.coin)
    if (coinIndex !== -1) {
      holdings.value[coinIndex].amount += rechargeForm.value.amount
      totalBalance.value += rechargeForm.value.amount
    }

    ElMessage.success(`充值 ${rechargeForm.value.amount} ${rechargeForm.value.coin} 申请已提交，请等待到账确认`)
    showRecharge.value = false
    rechargeForm.value = { coin: 'USDT', network: 'TRC20', amount: 0 }

  } catch (error) {
    console.error('充值失败:', error)
    ElMessage.error('充值申请失败，请重试')
  } finally {
    loading.close()
  }
}

// ===== 提现相关 =====
const withdrawForm = ref({
  address: '',
  amount: 0
})

const handleWithdraw = async () => {
  console.log('=== 提现按钮被点击 ===')
  console.log('提现地址:', withdrawForm.value.address)
  console.log('提现数量:', withdrawForm.value.amount)

  // 1. 验证表单
  if (!withdrawForm.value.address || withdrawForm.value.address.trim() === '') {
    ElMessage.warning('请输入提现地址')
    return
  }

  if (!withdrawForm.value.amount || withdrawForm.value.amount <= 0) {
    ElMessage.warning('请输入有效的提现数量')
    return
  }

  // 2. 检查余额是否足够（以 USDT 为例）
  const usdtHolding = holdings.value.find(h => h.symbol === 'USDT')
  if (!usdtHolding) {
    ElMessage.error('未找到 USDT 资产')
    return
  }

  if (usdtHolding.amount < withdrawForm.value.amount) {
    ElMessage.error(`余额不足！当前 USDT 余额: ${usdtHolding.amount.toFixed(4)}`)
    return
  }

  // 3. 显示加载状态
  const loading = ElLoading.service({
    lock: true,
    text: '提现处理中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    // 模拟 API 调用（实际项目中替换为真实的 API 请求）
    await new Promise(resolve => setTimeout(resolve, 1500))

    // 4. 扣减余额
    const usdtIndex = holdings.value.findIndex(h => h.symbol === 'USDT')
    if (usdtIndex !== -1) {
      holdings.value[usdtIndex].amount -= withdrawForm.value.amount
      totalBalance.value -= withdrawForm.value.amount
    }

    // 5. 生成订单号并添加到交易记录
    const now = new Date()
    const orderNo = `WIT${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}${String(Date.now()).slice(-6)}`

    console.log('=== 准备添加提现记录 ===')
    console.log('金额:', withdrawForm.value.amount)
    console.log('地址:', withdrawForm.value.address)
    console.log('订单号:', orderNo)

    // ✅ 添加到交易记录 store
    transactionStore.addWithdrawRecord(
        withdrawForm.value.amount,
        'USDT',
        withdrawForm.value.address,
        orderNo,
        'success'
    )

    // 打印当前所有记录
    console.log('=== 当前所有交易记录 ===', transactionStore.getRecords())

    // 6. 成功提示
    ElMessage.success(`成功提现 ${withdrawForm.value.amount} USDT 到 ${withdrawForm.value.address}`)

    // 7. 关闭弹窗并重置表单
    showWithdraw.value = false
    withdrawForm.value = { address: '', amount: 0 }

  } catch (error) {
    console.error('提现失败:', error)
    ElMessage.error(error.message || '提现失败，请重试')
  } finally {
    loading.close()
  }
}

// ===== 兑换 =====
const exchangeFrom = ref('USDT')
const exchangeTo = ref('BTC')
const exchangeAmount = ref(0)
const exchangeResult = computed(() => {
  const fromPrice = holdings.value.find(h => h.symbol === exchangeFrom.value)?.price || 1
  const toPrice = holdings.value.find(h => h.symbol === exchangeTo.value)?.price || 1
  return exchangeAmount.value * fromPrice / toPrice
})

// ===== 方法 =====
const refreshHoldings = () => {
  ElMessage.success('刷新成功')
}

const handleLogin = () => {
  ElMessage.success('登录成功')
  showLoginModal.value = false
}

const handleVerify = () => {
  ElMessage.info('跳转至KYC认证页面')
}

const handleBindEmail = () => {
  ElMessage.info('邮箱绑定功能开发中')
}

const handleChangePassword = () => {
  ElMessage.info('修改密码功能开发中')
}

const handleSetFundPassword = () => {
  ElMessage.info('设置资金密码功能开发中')
}

const handleRedeem = (item) => {
  ElMessage.success(`撤回 ${item.symbol} 成功`)
}

const openExchange = (item) => {
  exchangeFrom.value = item.symbol
  showExchange.value = true
}

const swapCurrencies = () => {
  const temp = exchangeFrom.value
  exchangeFrom.value = exchangeTo.value
  exchangeTo.value = temp
}

const handleExchange = () => {
  ElMessage.success(`兑换 ${exchangeAmount.value} ${exchangeFrom.value} → ${exchangeTo.value} 成功`)
  showExchange.value = false
}
</script>

<style scoped>
.assets-page {
  padding: 20px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
}

/* ===== 资产总览 ===== */
.assets-overview {
  background: #1a1a2e;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 20px;
  text-align: center;
}
.balance-label {
  color: #666;
  font-size: 14px;
}
.balance-amount {
  font-size: 48px;
  font-weight: bold;
  padding: 8px 0;
}
.currency-symbol {
  color: #409EFF;
  margin-right: 4px;
}
.amount {
  color: #fff;
}
.balance-change {
  font-size: 16px;
  padding: 4px 0 16px;
}
.balance-change.up { color: #00c853; }
.balance-change.down { color: #ff1744; }

.balance-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
.btn-action {
  padding: 8px 32px;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-weight: bold;
  font-size: 14px;
}
.btn-action {
  background: #409EFF;
  color: #fff;
}
.btn-withdraw {
  background: #E6A23C;
  color: #fff;
}
.btn-exchange {
  background: #00c853;
  color: #fff;
}

.login-prompt {
  margin-top: 16px;
}
.btn-login {
  padding: 8px 48px;
  border: 1px solid #409EFF;
  border-radius: 20px;
  background: transparent;
  color: #409EFF;
  cursor: pointer;
  font-size: 14px;
}

/* ===== 持有币种 ===== */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 {
  margin: 0;
  font-size: 18px;
}
.btn-refresh {
  background: transparent;
  border: 1px solid #2a2a3e;
  border-radius: 4px;
  padding: 4px 12px;
  color: #999;
  cursor: pointer;
}

.holding-item {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 12px 16px;
  margin-bottom: 8px;
  border: 1px solid #2a2a3e;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.holding-left {
  display: flex;
  gap: 12px;
  align-items: center;
}
.holding-symbol {
  font-weight: bold;
  font-size: 16px;
}
.holding-name {
  color: #666;
  font-size: 13px;
}
.holding-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.holding-amount {
  color: #fff;
}
.holding-price {
  color: #999;
  font-size: 13px;
}
.holding-pnl {
  font-weight: bold;
  min-width: 60px;
  text-align: right;
}
.holding-pnl.up { color: #00c853; }
.holding-pnl.down { color: #ff1744; }

.holding-actions {
  display: flex;
  gap: 6px;
}
.btn-small {
  padding: 4px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 12px;
}
.btn-redeem {
  background: #ff1744;
  color: #fff;
}
.btn-exchange-sm {
  background: #409EFF;
  color: #fff;
}

/* ===== 安全中心 ===== */
.security-section {
  margin-top: 20px;
  background: #1a1a2e;
  border-radius: 12px;
  padding: 16px;
}
.security-list {
  margin-top: 12px;
}
.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #2a2a3e;
}
.security-item:last-child {
  border-bottom: none;
}
.security-left {
  display: flex;
  gap: 16px;
  align-items: center;
}
.security-label {
  color: #999;
  font-size: 14px;
  min-width: 80px;
}
.security-status {
  font-size: 14px;
}
.security-status.verified {
  color: #00c853;
}
.security-status.unverified {
  color: #E6A23C;
}
.btn-security {
  background: transparent;
  border: 1px solid #2a2a3e;
  border-radius: 4px;
  padding: 4px 12px;
  color: #999;
  cursor: pointer;
}
.btn-security-action {
  background: transparent;
  border: 1px solid #409EFF;
  border-radius: 4px;
  padding: 4px 16px;
  color: #409EFF;
  cursor: pointer;
  font-size: 13px;
}
.btn-security-action:hover {
  background: #409EFF;
  color: #fff;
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
  max-width: 420px;
  width: 95%;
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
.modal-input {
  width: 100%;
  padding: 10px 12px;
  background: #0d0d1a;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #fff;
  margin-bottom: 12px;
  box-sizing: border-box;
}
.modal-input:focus {
  outline: none;
  border-color: #409EFF;
}
.modal-select {
  width: 100%;
  padding: 10px 12px;
  background: #0d0d1a;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #fff;
  margin-bottom: 12px;
}

.btn-submit {
  width: 100%;
  padding: 10px;
  background: #409EFF;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
}
.btn-submit:disabled {
  background: #2a2a3e;
  cursor: not-allowed;
}
.btn-login-submit {
  width: 100%;
  padding: 10px;
  background: #409EFF;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
}

/* ===== 充值弹窗 ===== */
.recharge-modal {
  max-width: 480px;
  width: 95%;
  max-height: 90vh;
  overflow-y: auto;
}

.recharge-field {
  margin-bottom: 16px;
}

.field-label {
  display: block;
  color: #999;
  font-size: 13px;
  margin-bottom: 6px;
}

/* 币种选择 */
.coin-selector {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.coin-option {
  padding: 6px 14px;
  border: 1px solid #2a2a3e;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  background: #0d0d1a;
  display: flex;
  align-items: center;
  gap: 6px;
}

.coin-option:hover {
  border-color: #409EFF;
}

.coin-option.active {
  border-color: #409EFF;
  background: rgba(64, 158, 255, 0.15);
}

.coin-option .coin-symbol {
  font-weight: bold;
  font-size: 14px;
}

.coin-option .coin-name {
  color: #666;
  font-size: 12px;
}

/* 网络选择 */
.network-selector {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.network-option {
  padding: 4px 14px;
  border: 1px solid #2a2a3e;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
  background: #0d0d1a;
}

.network-option:hover {
  border-color: #409EFF;
}

.network-option.active {
  border-color: #409EFF;
  background: rgba(64, 158, 255, 0.15);
  color: #409EFF;
}

/* 地址输入框 */
.address-wrapper {
  display: flex;
  gap: 8px;
}

.address-input {
  flex: 1;
  padding: 10px 12px;
  background: #0d0d1a;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #409EFF;
  font-size: 13px;
  font-family: monospace;
  box-sizing: border-box;
  outline: none;
  user-select: all;
  cursor: text;
}

.btn-copy {
  padding: 8px 16px;
  background: #409EFF;
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  white-space: nowrap;
  transition: background 0.2s;
}

.btn-copy:hover {
  background: #66b1ff;
}

.btn-copy svg {
  flex-shrink: 0;
}

/* 充值信息 */
.recharge-info-box {
  background: #0d0d1a;
  border-radius: 8px;
  padding: 12px 16px;
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
}

.info-label {
  color: #666;
  font-size: 13px;
}

.info-value {
  color: #fff;
  font-size: 13px;
}

/* 温馨提示 */
.recharge-tip {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-top: 12px;
  padding: 10px 12px;
  background: rgba(230, 162, 60, 0.1);
  border-radius: 6px;
  border-left: 3px solid #E6A23C;
}

.tip-icon {
  font-size: 14px;
  flex-shrink: 0;
}

.tip-text {
  color: #E6A23C;
  font-size: 12px;
  line-height: 1.4;
}

/* ===== 兑换 ===== */
.exchange-modal .exchange-row {
  display: flex;
  gap: 8px;
  align-items: center;
}
.exchange-modal .modal-select {
  flex: 1;
}
.btn-swap {
  background: #2a2a3e;
  border: none;
  border-radius: 50%;
  padding: 8px;
  color: #fff;
  cursor: pointer;
  font-size: 18px;
}
.exchange-rate {
  text-align: center;
  padding: 12px 0;
  color: #999;
}
.rate-value {
  color: #409EFF;
  font-weight: bold;
}

.empty-state {
  text-align: center;
  padding: 20px 0;
  color: #666;
}
</style>