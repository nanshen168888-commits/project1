<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>支付订单列表</span>
          <el-button type="primary" @click="showCreate = true">创建支付订单</el-button>
        </div>
      </template>

      <el-table :data="payments" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="订单编号" width="200" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            {{ row.amount }} {{ row.currency }}
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { paymentApi } from '@/api/payment'

const loading = ref(false)
const payments = ref([])

const getStatusLabel = (status) => {
  const map = { 'PENDING': '待支付', 'PAID': '已支付', 'FAILED': '失败', 'CANCELLED': '已取消' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 'PENDING': 'warning', 'PAID': 'success', 'FAILED': 'danger', 'CANCELLED': 'info' }
  return map[status] || 'info'
}

const loadPayments = async () => {
  loading.value = true
  try {
    const res = await paymentApi.userPayments(10)
    if (res.code === 200 && res.data) {
      payments.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载支付订单失败')
  } finally {
    loading.value = false
  }
}

const handleDetail = (row) => {
  ElMessage.info(`订单: ${row.orderNo}, 状态: ${row.status}`)
}

onMounted(loadPayments)
</script>