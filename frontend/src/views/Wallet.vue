<template>
  <div>
    <!-- 搜索栏 -->
    <el-card style="margin-bottom:20px">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户ID">
          <el-input v-model="searchForm.userId" placeholder="请输入用户ID" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 钱包列表 -->
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>钱包列表</span>
          <el-button type="primary" @click="showCreate = true">创建钱包</el-button>
        </div>
      </template>

      <el-table :data="wallets" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="balance" label="余额" width="150">
          <template #default="{ row }">
            <span style="color:#67C23A;font-weight:bold">{{ row.balance }} {{ row.currency }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="frozenBalance" label="冻结余额" width="150" />
        <el-table-column prop="currency" label="币种" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleRecharge(row)">充值</el-button>
            <el-button size="small" type="warning" @click="handleWithdraw(row)">提现</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 充值对话框 -->
    <el-dialog v-model="showRecharge" title="充值" width="400px">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="用户ID">
          <el-input v-model="rechargeForm.userId" disabled />
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="rechargeForm.amount" :precision="2" :min="0.01" style="width:100%" />
        </el-form-item>
        <el-form-item label="币种">
          <el-select v-model="rechargeForm.currency" style="width:100%">
            <el-option label="USDT" value="USDT" />
            <el-option label="CNY" value="CNY" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="rechargeForm.remark" placeholder="充值备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" @click="submitRecharge">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 创建钱包对话框 -->
    <el-dialog v-model="showCreate" title="创建钱包" width="400px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="用户ID">
          <el-input-number v-model="createForm.userId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="币种">
          <el-select v-model="createForm.currency" style="width:100%">
            <el-option label="USDT" value="USDT" />
            <el-option label="CNY" value="CNY" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确认创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { walletApi } from '@/api/wallet'

const loading = ref(false)
const wallets = ref([])
const showRecharge = ref(false)
const showCreate = ref(false)

const searchForm = reactive({ userId: '' })

const rechargeForm = reactive({
  userId: '',
  amount: 0,
  currency: 'USDT',
  remark: '管理员充值'
})

const createForm = reactive({
  userId: '',
  currency: 'USDT'
})

const loadWallets = async () => {
  loading.value = true
  try {
    // 获取所有用户，然后查询每个用户的钱包
    const { userApi } = await import('@/api/user')
    const res = await userApi.list()
    if (res.code === 200 && res.data) {
      const walletList = []
      for (const user of res.data) {
        try {
          const walletRes = await walletApi.balance(user.id, 'USDT')
          if (walletRes.code === 200 && walletRes.data) {
            walletList.push({
              ...walletRes.data,
              userId: user.id,
              username: user.username
            })
          }
        } catch (e) {
          // 用户没有钱包，跳过
        }
      }
      wallets.value = walletList
    }
  } catch (e) {
    ElMessage.error('加载钱包失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  if (searchForm.userId) {
    loadWalletByUser(searchForm.userId)
  } else {
    loadWallets()
  }
}

const loadWalletByUser = async (userId) => {
  try {
    const res = await walletApi.balance(userId, 'USDT')
    if (res.code === 200 && res.data) {
      wallets.value = [{ ...res.data, userId: parseInt(userId) }]
    } else {
      wallets.value = []
      ElMessage.warning('该用户没有钱包')
    }
  } catch (e) {
    ElMessage.error('查询失败')
  }
}

const resetSearch = () => {
  searchForm.userId = ''
  loadWallets()
}

const handleRecharge = (row) => {
  rechargeForm.userId = row.userId
  rechargeForm.amount = 0
  showRecharge.value = true
}

const submitRecharge = async () => {
  if (rechargeForm.amount <= 0) {
    ElMessage.warning('请输入金额')
    return
  }
  try {
    const res = await walletApi.recharge({
      userId: rechargeForm.userId,
      amount: rechargeForm.amount,
      currency: rechargeForm.currency,
      remark: rechargeForm.remark
    })
    if (res.code === 200) {
      ElMessage.success('充值成功')
      showRecharge.value = false
      loadWallets()
    } else {
      ElMessage.error(res.message || '充值失败')
    }
  } catch (e) {
    ElMessage.error('充值失败')
  }
}

const handleWithdraw = (row) => {
  ElMessage.info('提现功能开发中...')
}

const submitCreate = async () => {
  if (!createForm.userId) {
    ElMessage.warning('请输入用户ID')
    return
  }
  try {
    const res = await walletApi.create(createForm.userId, createForm.currency)
    if (res.code === 200) {
      ElMessage.success('钱包创建成功')
      showCreate.value = false
      loadWallets()
    } else {
      ElMessage.error(res.message || '创建失败')
    }
  } catch (e) {
    ElMessage.error('创建失败')
  }
}

onMounted(loadWallets)
</script>