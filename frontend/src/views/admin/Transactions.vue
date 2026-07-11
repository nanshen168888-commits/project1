<template>
  <div>
    <el-card>
      <template #header>
        <span>💳 充值/提现/借款</span>
      </template>
      <el-table :data="transactions" stripe>
        <el-table-column prop="uid" label="UID" width="100" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === '充值' ? 'success' : row.type === '提现' ? 'warning' : 'info'">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">${{ row.amount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '成功' ? 'success' : row.status === '失败' ? 'danger' : 'warning'">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="失败原因" width="200" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="handleApprove(row)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const transactions = ref([
  { id: 1, uid: '10001', type: '充值', amount: 500, status: '待审核', reason: '' },
  { id: 2, uid: '10002', type: '提现', amount: 200, status: '失败', reason: '余额不足' },
  { id: 3, uid: '10003', type: '借款', amount: 1000, status: '待审核', reason: '' }
])

const handleApprove = (row) => {
  row.status = '成功'
  ElMessage.success(`审核通过`)
}

const handleReject = (row) => {
  row.status = '失败'
  row.reason = '审核不通过'
  ElMessage.success(`已拒绝`)
}
</script>