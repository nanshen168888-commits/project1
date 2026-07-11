<template>
  <div>
    <el-card>
      <template #header>
        <span>📋 KYC 认证管理</span>
      </template>
      <el-table :data="kycList" stripe>
        <el-table-column prop="email" label="用户账户信息" width="200" />
        <el-table-column prop="registerTime" label="注册时间" width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.status === '通过' ? 'success' : row.status === '失败' ? 'danger' : 'warning'">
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

const kycList = ref([
  { id: 1, email: 'user1@example.com', registerTime: '2026-07-01 10:00:00', status: '待审核', reason: '' },
  { id: 2, email: 'user2@example.com', registerTime: '2026-07-02 14:30:00', status: '失败', reason: '身份证不清晰' },
  { id: 3, email: 'user3@example.com', registerTime: '2026-07-03 09:15:00', status: '通过', reason: '' }
])

const handleApprove = (row) => {
  row.status = '通过'
  ElMessage.success('KYC 审核通过')
}

const handleReject = (row) => {
  row.status = '失败'
  row.reason = '资料不完整'
  ElMessage.success('已拒绝')
}
</script>