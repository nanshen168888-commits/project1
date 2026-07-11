<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>KYC 申请列表</span>
          <el-radio-group v-model="filterStatus" @change="loadKycList">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="PENDING">待审核</el-radio-button>
            <el-radio-button label="APPROVED">已通过</el-radio-button>
            <el-radio-button label="REJECTED">已拒绝</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="kycList" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="idCardNo" label="身份证号" width="180" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <template v-if="row.status === 'PENDING'">
              <el-button size="small" type="success" @click="handleAudit(row, 'APPROVE')">通过</el-button>
              <el-button size="small" type="danger" @click="handleAudit(row, 'REJECT')">拒绝</el-button>
            </template>
            <el-button size="small" type="primary" @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="showDetail" title="KYC 详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户ID">{{ detailData.userId }}</el-descriptions-item>
        <el-descriptions-item label="真实姓名">{{ detailData.realName }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ detailData.idCardNo }}</el-descriptions-item>
        <el-descriptions-item label="国籍">{{ detailData.country || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ detailData.gender === 'MALE' ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ detailData.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(detailData.status)">{{ getStatusLabel(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ detailData.submitTime }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.rejectReason" label="拒绝原因">{{ detailData.rejectReason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { kycApi } from '@/api/kyc'

const loading = ref(false)
const kycList = ref([])
const filterStatus = ref('')
const showDetail = ref(false)
const detailData = ref({})

const getStatusLabel = (status) => {
  const map = { 'PENDING': '待审核', 'APPROVED': '已通过', 'REJECTED': '已拒绝' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 'PENDING': 'warning', 'APPROVED': 'success', 'REJECTED': 'danger' }
  return map[status] || 'info'
}

const loadKycList = async () => {
  loading.value = true
  try {
    const res = await kycApi.list(filterStatus.value)
    if (res.code === 200 && res.data) {
      kycList.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载KYC列表失败')
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, action) => {
  const actionText = action === 'APPROVE' ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定要${actionText}该KYC申请吗？`, '提示', { type: 'warning' })

    let rejectReason = ''
    if (action === 'REJECT') {
      const { value } = await ElMessageBox.prompt('请输入拒绝原因', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'textarea'
      })
      rejectReason = value
    }

    const res = await kycApi.audit({
      kycId: row.id,
      auditorId: 1,
      auditorName: '管理员',
      action: action,
      rejectReason: rejectReason,
      remark: `审核${actionText}`
    })
    if (res.code === 200) {
      ElMessage.success(`审核${actionText}成功`)
      loadKycList()
    } else {
      ElMessage.error(res.message || '审核失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('审核失败')
  }
}

const handleDetail = (row) => {
  detailData.value = row
  showDetail.value = true
}

onMounted(loadKycList)
</script>