<template>
  <el-card>
    <template #header>我的合约</template>
    <el-table :data="contracts" stripe v-loading="loading">
      <el-table-column prop="contractNo" label="合约编号" width="200" />
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="partyAName" label="甲方" width="100" />
      <el-table-column prop="partyBName" label="乙方" width="100" />
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" type="primary" :disabled="row.status !== 'PENDING'" @click="handleSign(row)">
            签署
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { contractApi } from '@/api/contract'

const userStore = useUserStore()
const loading = ref(false)
const contracts = ref([])

const getStatusLabel = (status) => {
  const map = { 'DRAFT': '草稿', 'PENDING': '待签署', 'SIGNED': '已签署', 'CANCELLED': '已取消' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 'DRAFT': 'info', 'PENDING': 'warning', 'SIGNED': 'success', 'CANCELLED': 'danger' }
  return map[status] || 'info'
}

const loadContracts = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  loading.value = true
  try {
    const res = await contractApi.getUserContracts(userId)
    if (res.code === 200 && res.data) {
      contracts.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载合约失败')
  } finally {
    loading.value = false
  }
}

const handleSign = async (row) => {
  try {
    const res = await contractApi.sign({
      contractId: row.id,
      userId: userStore.userInfo?.userId,
      signType: 'ELECTRONIC',
      remark: '用户签署'
    })
    if (res.code === 200) {
      ElMessage.success('签署成功')
      loadContracts()
    } else {
      ElMessage.error(res.message || '签署失败')
    }
  } catch (e) {
    ElMessage.error('签署失败')
  }
}

onMounted(loadContracts)
</script>