<template>
  <div class="loan-page">
    <!-- ===== 借款条件 ===== -->
    <el-card class="condition-card">
      <div class="condition-content">
        <el-icon :size="48" color="#E6A23C"><Warning /></el-icon>
        <h3>借款条件</h3>
        <p>账户需要达到 <strong>50,000 USDT</strong> 才能申请借款</p>
        <el-progress
            :percentage="progressPercent"
            :color="progressColor"
            :format="formatProgress"
        />
        <div class="condition-actions">
          <el-button type="primary" :disabled="!canApply" @click="showApply = true">
            {{ canApply ? '申请借款' : '暂不符合条件' }}
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- ===== 借款记录 ===== -->
    <el-card style="margin-top:20px">
      <template #header>
        <span>借款记录</span>
      </template>
      <el-table :data="loanRecords" stripe>
        <el-table-column prop="amount" label="借款金额" width="120">
          <template #default="{ row }">${{ row.amount.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rejectReason" label="拒绝原因" />
        <el-table-column prop="createTime" label="申请时间" width="180" />
      </el-table>
    </el-card>

    <!-- ===== 申请弹窗 ===== -->
    <el-dialog v-model="showApply" title="借款申请" width="500px">
      <el-form :model="applyForm" label-width="100px">
        <el-form-item label="借款金额">
          <el-input-number v-model="applyForm.amount" :min="1000" :max="100000" style="width:100%" />
          <span style="color:#999;font-size:12px;">最低1000 USDT</span>
        </el-form-item>
        <el-form-item label="国籍">
          <el-input v-model="applyForm.nationality" placeholder="请输入国籍" />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="applyForm.fullName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="证件类型">
          <el-radio-group v-model="applyForm.idType">
            <el-radio-button label="passport">护照</el-radio-button>
            <el-radio-button label="id_card">身份证</el-radio-button>
            <el-radio-button label="driver_license">驾驶证</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="上传文件">
          <el-upload
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
          >
            <el-button size="small">选择文件</el-button>
            <template #tip>
              <div style="color:#999;font-size:12px;">请上传证件正面照片</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApply = false">取消</el-button>
        <el-button type="primary" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

// ===== 状态 =====
const showApply = ref(false)
const totalBalance = ref(52000) // 模拟余额

// ===== 借款记录 =====
const loanRecords = ref([
  { id: 1, amount: 5000, status: 'APPROVED', rejectReason: '', createTime: '2026-07-10 10:30:00' },
  { id: 2, amount: 8000, status: 'REJECTED', rejectReason: '资料不完整', createTime: '2026-07-09 14:20:00' },
  { id: 3, amount: 3000, status: 'PENDING', rejectReason: '', createTime: '2026-07-11 08:15:00' }
])

// ===== 申请表单 =====
const applyForm = ref({
  amount: 5000,
  nationality: '',
  fullName: '',
  idType: 'id_card'
})

// ===== 计算属性 =====
const progressPercent = computed(() => {
  const max = 50000
  const current = Math.min(totalBalance.value, max)
  return (current / max) * 100
})

const progressColor = computed(() => {
  if (progressPercent.value >= 100) return '#67C23A'
  if (progressPercent.value >= 80) return '#E6A23C'
  return '#F56C6C'
})

const canApply = computed(() => {
  return totalBalance.value >= 50000
})

// ===== 方法 =====
const formatProgress = () => {
  return `${totalBalance.value.toFixed(0)} / 50,000 USDT`
}

const getStatusLabel = (status) => {
  const map = { PENDING: '审核中', APPROVED: '已通过', REJECTED: '已拒绝' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const handleFileChange = (file) => {
  ElMessage.success(`已选择: ${file.name}`)
}

const submitApply = () => {
  if (!applyForm.value.nationality || !applyForm.value.fullName) {
    ElMessage.warning('请填写完整信息')
    return
  }
  ElMessage.success('借款申请已提交，请等待审核')
  showApply.value = false
  loanRecords.value.unshift({
    id: Date.now(),
    amount: applyForm.value.amount,
    status: 'PENDING',
    rejectReason: '',
    createTime: new Date().toLocaleString()
  })
}
</script>

<style scoped>
.loan-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.condition-card {
  text-align: center;
  padding: 30px 0;
}
.condition-content {
  max-width: 400px;
  margin: 0 auto;
}
.condition-content h3 {
  margin: 16px 0 8px;
}
.condition-content p {
  color: #666;
}
.condition-actions {
  margin-top: 20px;
}
</style>