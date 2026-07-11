<template>
  <div class="withdraw-page">
    <div class="withdraw-header">
      <h2>提现</h2>
      <button class="btn-back" @click="$router.back()">返回</button>
    </div>

    <div class="withdraw-card">
      <div class="balance-info">
        <span class="label">可用余额</span>
        <span class="value">{{ availableBalance }} {{ form.currency }}</span>
      </div>

      <div class="form-group">
        <label>选择币种</label>
        <select v-model="form.currency" class="form-select" @change="loadBalance">
          <option value="USDT">USDT</option>
          <option value="BTC">BTC</option>
          <option value="ETH">ETH</option>
        </select>
      </div>

      <div class="form-group">
        <label>提现地址</label>
        <input
            type="text"
            v-model="form.address"
            placeholder="请输入提现地址"
            class="form-input"
        />
      </div>

      <div class="form-group">
        <label>提现数量</label>
        <input
            type="number"
            v-model="form.amount"
            placeholder="请输入提现数量"
            class="form-input"
            min="0"
            step="0.01"
        />
        <button class="btn-max" @click="setMaxAmount">全部</button>
      </div>

      <div class="form-group">
        <label>备注</label>
        <input
            type="text"
            v-model="form.remark"
            placeholder="请输入备注（可选）"
            class="form-input"
        />
      </div>

      <div class="fee-info">
        <span>手续费: {{ fee }} {{ form.currency }}</span>
        <span>实际到账: {{ actualAmount }} {{ form.currency }}</span>
      </div>

      <button class="btn-submit" @click="handleWithdraw" :disabled="!canSubmit || submitting">
        {{ submitting ? '提交中...' : '提交提现' }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { walletApi } from '@/api/wallet'

const router = useRouter()
const userStore = useUserStore()

const form = ref({
  currency: 'USDT',
  address: '',
  amount: 0,
  remark: ''
})

const submitting = ref(false)
const fee = ref(0.5)
const availableBalance = ref(0)

// 计算实际到账
const actualAmount = computed(() => {
  return Math.max(0, form.value.amount - fee.value)
})

// 是否可提交
const canSubmit = computed(() => {
  return form.value.address &&
      form.value.address.trim() !== '' &&
      form.value.amount > 0 &&
      actualAmount.value > 0 &&
      form.value.amount <= availableBalance.value
})

// 加载余额
const loadBalance = async () => {
  try {
    const userId = userStore.userId || userStore.user?.id
    if (!userId) return

    const res = await walletApi.balance(userId, form.value.currency)
    console.log('余额查询结果:', res)
    if (res.code === 200 && res.data) {
      availableBalance.value = res.data.balance || res.data.availableBalance || 0
    } else {
      availableBalance.value = 0
    }
  } catch (error) {
    console.error('加载余额失败:', error)
    availableBalance.value = 0
  }
}

// 设置最大金额
const setMaxAmount = () => {
  form.value.amount = Math.max(0, availableBalance.value - fee.value)
}

// 提现提交
const handleWithdraw = async () => {
  if (!canSubmit.value) return

  submitting.value = true
  try {
    const userId = userStore.userId || userStore.user?.id

    const requestData = {
      userId: userId,
      amount: form.value.amount,
      currency: form.value.currency,
      address: form.value.address,
      remark: form.value.remark || '用户提现'
    }

    console.log('提现请求数据:', requestData)

    const res = await walletApi.withdraw(requestData)

    console.log('提现响应:', res)

    if (res.code === 200) {
      ElMessage.success('提现申请已提交，请等待审核')
      setTimeout(() => {
        router.push('/user/assets')
      }, 1500)
    } else {
      ElMessage.error(res.message || '提现失败，请重试')
    }
  } catch (error) {
    console.error('提现失败:', error)
    ElMessage.error(error.response?.data?.message || '提现失败，请重试')
  } finally {
    submitting.value = false
  }
}

// 页面加载时获取余额
onMounted(() => {
  loadBalance()
})
</script>

<style scoped>
.withdraw-page {
  padding: 20px;
  background: #0d0d1a;
  min-height: 100vh;
  color: #fff;
}
.withdraw-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.btn-back {
  padding: 6px 16px;
  background: transparent;
  border: 1px solid #2a2a3e;
  border-radius: 6px;
  color: #999;
  cursor: pointer;
}
.btn-back:hover {
  border-color: #409EFF;
  color: #fff;
}
.withdraw-card {
  background: #1a1a2e;
  border-radius: 12px;
  padding: 24px;
}
.balance-info {
  display: flex;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid #2a2a3e;
  margin-bottom: 20px;
}
.balance-info .value {
  color: #409EFF;
  font-weight: bold;
  font-size: 18px;
}
.form-group {
  margin-bottom: 16px;
}
.form-group label {
  display: block;
  color: #999;
  font-size: 14px;
  margin-bottom: 6px;
}
.form-input, .form-select {
  width: 100%;
  padding: 10px 12px;
  background: #0d0d1a;
  border: 1px solid #2a2a3e;
  border-radius: 8px;
  color: #fff;
  box-sizing: border-box;
  outline: none;
}
.form-input:focus, .form-select:focus {
  border-color: #409EFF;
}
.btn-max {
  margin-top: 6px;
  padding: 4px 12px;
  background: #2a2a3e;
  border: none;
  border-radius: 4px;
  color: #409EFF;
  cursor: pointer;
}
.btn-max:hover {
  background: #3a3a4e;
}
.fee-info {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  color: #999;
  font-size: 14px;
}
.btn-submit {
  width: 100%;
  padding: 12px;
  background: #409EFF;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
  margin-top: 12px;
  transition: background 0.3s;
}
.btn-submit:hover:not(:disabled) {
  background: #66b1ff;
}
.btn-submit:disabled {
  background: #2a2a3e;
  cursor: not-allowed;
}
</style>