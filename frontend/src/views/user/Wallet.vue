<template>
  <div>
    <el-card>
      <template #header>
        <span>我的钱包</span>
      </template>
      <div class="wallet-info">
        <div class="balance-card">
          <div class="balance-label">总余额</div>
          <div class="balance-amount">{{ balance }} USDT</div>
          <div class="balance-actions">
            <el-button type="primary" @click="showRecharge = true">充值</el-button>
            <el-button type="warning" @click="showWithdraw = true">提现</el-button>
          </div>
        </div>
        <el-table :data="transactions" stripe style="margin-top:20px" v-loading="loading">
          <el-table-column prop="txnNo" label="交易编号" width="200" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="row.type === 'DEPOSIT' ? 'success' : 'warning'">
                {{ row.type === 'DEPOSIT' ? '充值' : '提现' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="amount" label="金额" width="150">
            <template #default="{ row }">
              <span :style="{ color: row.type === 'DEPOSIT' ? '#67C23A' : '#F56C6C' }">
                {{ row.type === 'DEPOSIT' ? '+' : '-' }}{{ row.amount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.status === 'SUCCESS' ? 'success' : 'warning'">
                {{ row.status === 'SUCCESS' ? '成功' : '待处理' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="时间" width="180" />
        </el-table>
      </div>
    </el-card>

    <!-- 充值对话框 -->
    <el-dialog v-model="showRecharge" title="充值" width="400px">
      <el-form label-width="80px">
        <el-form-item label="金额">
          <el-input-number v-model="rechargeAmount" :precision="2" :min="10" style="width:100%" />
        </el-form-item>
        <el-form-item label="币种">
          <el-input value="USDT" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 提现对话框 -->
    <el-dialog v-model="showWithdraw" title="提现" width="400px">
      <el-form label-width="80px">
        <el-form-item label="金额">
          <el-input-number v-model="withdrawAmount" :precision="2" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="币种">
          <el-input value="USDT" disabled />
        </el-form-item>
        <el-form-item label="提现地址">
          <el-input v-model="withdrawAddress" placeholder="请输入提现地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showWithdraw = false">取消</el-button>
        <el-button type="warning" @click="submitWithdraw">确认提现</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { walletApi } from '@/api/wallet'

const userStore = useUserStore()
const loading = ref(false)
const balance = ref(0)
const transactions = ref([])
const showRecharge = ref(false)
const showWithdraw = ref(false)
const rechargeAmount = ref(0)
const withdrawAmount = ref(0)
const withdrawAddress = ref('')

const loadWallet = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  loading.value = true
  try {
    const res = await walletApi.balance(userId)
    if (res.code === 200 && res.data) {
      balance.value = res.data.balance
    }
    const txnRes = await walletApi.transactions(userId)
    if (txnRes.code === 200 && txnRes.data) {
      transactions.value = txnRes.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载钱包失败')
  } finally {
    loading.value = false
  }
}

const submitRecharge = async () => {
  if (rechargeAmount.value < 10) {
    ElMessage.warning('最低充值10 USDT')
    return
  }
  try {
    const res = await walletApi.recharge({
      userId: userStore.userInfo?.userId,
      amount: rechargeAmount.value,
      currency: 'USDT',
      remark: '用户充值'
    })
    if (res.code === 200) {
      ElMessage.success('充值成功')
      showRecharge.value = false
      loadWallet()
    } else {
      ElMessage.error(res.message || '充值失败')
    }
  } catch (e) {
    ElMessage.error('充值失败')
  }
}

const submitWithdraw = async () => {
  if (withdrawAmount.value < 1) {
    ElMessage.warning('最低提现1 USDT')
    return
  }
  if (!withdrawAddress.value) {
    ElMessage.warning('请输入提现地址')
    return
  }
  try {
    const res = await walletApi.withdraw({
      userId: userStore.userInfo?.userId,
      amount: withdrawAmount.value,
      currency: 'USDT',
      address: withdrawAddress.value,
      remark: '用户提现'
    })
    if (res.code === 200) {
      ElMessage.success('提现申请成功')
      showWithdraw.value = false
      loadWallet()
    } else {
      ElMessage.error(res.message || '提现失败')
    }
  } catch (e) {
    ElMessage.error('提现失败')
  }
}

onMounted(loadWallet)
</script>

<style scoped>
.wallet-info {
  padding: 10px 0;
}
.balance-card {
  text-align: center;
  padding: 30px;
  background: #f0f9ff;
  border-radius: 12px;
}
.balance-label {
  font-size: 16px;
  color: #666;
}
.balance-amount {
  font-size: 48px;
  font-weight: bold;
  color: #409EFF;
  padding: 16px 0;
}
.balance-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
}
</style>