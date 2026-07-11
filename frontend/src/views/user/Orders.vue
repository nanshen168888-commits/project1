<template>
  <el-card>
    <template #header>我的订单</template>
    <el-table :data="orders" stripe v-loading="loading">
      <el-table-column prop="orderNo" label="订单编号" width="200" />
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="{ row }">{{ row.amount }} {{ row.currency }}</template>
      </el-table-column>
      <el-table-column prop="paymentMethod" label="支付方式" width="120" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="时间" width="180" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { paymentApi } from '@/api/payment'

const userStore = useUserStore()
const loading = ref(false)
const orders = ref([])

const getStatusLabel = (status) => {
  const map = { 'PENDING': '待支付', 'PAID': '已支付', 'FAILED': '失败', 'CANCELLED': '已取消' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 'PENDING': 'warning', 'PAID': 'success', 'FAILED': 'danger', 'CANCELLED': 'info' }
  return map[status] || 'info'
}

const loadOrders = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  loading.value = true
  try {
    const res = await paymentApi.userPayments(userId)
    if (res.code === 200 && res.data) {
      orders.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载订单失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadOrders)
</script>