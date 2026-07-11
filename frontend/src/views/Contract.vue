<template>
  <div>
    <el-card>
      <template #header>
        <div style="display:flex;justify-content:space-between;align-items:center">
          <span>合约列表</span>
          <el-button type="primary" @click="showCreate = true">创建合约</el-button>
        </div>
      </template>

      <el-table :data="contracts" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="contractNo" label="合约编号" width="180" />
        <el-table-column prop="title" label="标题" width="150" />
        <el-table-column prop="partyAName" label="甲方" width="100" />
        <el-table-column prop="partyBName" label="乙方" width="100" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            ¥{{ row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="handleSign(row)">签署</el-button>
            <el-button size="small" type="danger" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建合约对话框 -->
    <el-dialog v-model="showCreate" title="创建合约" width="500px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="createForm.title" placeholder="合约标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="createForm.content" type="textarea" :rows="3" placeholder="合约内容" />
        </el-form-item>
        <el-form-item label="甲方ID">
          <el-input-number v-model="createForm.partyA" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="甲方名称">
          <el-input v-model="createForm.partyAName" placeholder="甲方名称" />
        </el-form-item>
        <el-form-item label="乙方ID">
          <el-input-number v-model="createForm.partyB" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="乙方名称">
          <el-input v-model="createForm.partyBName" placeholder="乙方名称" />
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="createForm.amount" :precision="2" :min="0" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="createForm.remark" placeholder="备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreate = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">确认创建</el-button>
      </template>
    </el-dialog>

    <!-- 签署对话框 -->
    <el-dialog v-model="showSign" title="签署合约" width="400px">
      <el-form :model="signForm" label-width="80px">
        <el-form-item label="合约ID">
          <el-input v-model="signForm.contractId" disabled />
        </el-form-item>
        <el-form-item label="用户ID">
          <el-input-number v-model="signForm.userId" :min="1" style="width:100%" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="signForm.remark" placeholder="签署备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSign = false">取消</el-button>
        <el-button type="primary" @click="submitSign">确认签署</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { contractApi } from '@/api/contract'

const loading = ref(false)
const contracts = ref([])
const showCreate = ref(false)
const showSign = ref(false)

const createForm = ref({
  title: '',
  content: '',
  partyA: '',
  partyAName: '',
  partyB: '',
  partyBName: '',
  amount: 0,
  remark: ''
})

const signForm = ref({
  contractId: '',
  userId: '',
  signType: 'ELECTRONIC',
  remark: ''
})

const getStatusLabel = (status) => {
  const map = {
    'DRAFT': '草稿',
    'PENDING': '待签署',
    'SIGNED': '已签署',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    'DRAFT': 'info',
    'PENDING': 'warning',
    'SIGNED': 'success',
    'COMPLETED': 'primary',
    'CANCELLED': 'danger'
  }
  return map[status] || 'info'
}

const loadContracts = async () => {
  loading.value = true
  try {
    // 获取 admin2 用户的合约（userId=10）
    const res = await contractApi.getUserContracts(10)
    if (res.code === 200 && res.data) {
      contracts.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载合约失败')
  } finally {
    loading.value = false
  }
}

const submitCreate = async () => {
  try {
    const res = await contractApi.create(createForm.value)
    if (res.code === 200) {
      ElMessage.success('合约创建成功')
      showCreate.value = false
      createForm.value = { title: '', content: '', partyA: '', partyAName: '', partyB: '', partyBName: '', amount: 0, remark: '' }
      loadContracts()
    } else {
      ElMessage.error(res.message || '创建失败')
    }
  } catch (e) {
    ElMessage.error('创建失败')
  }
}

const handleSign = (row) => {
  signForm.value.contractId = row.id
  signForm.value.userId = ''
  showSign.value = true
}

const submitSign = async () => {
  if (!signForm.value.userId) {
    ElMessage.warning('请输入签署用户ID')
    return
  }
  try {
    const res = await contractApi.sign(signForm.value)
    if (res.code === 200) {
      ElMessage.success('签署成功')
      showSign.value = false
      loadContracts()
    } else {
      ElMessage.error(res.message || '签署失败')
    }
  } catch (e) {
    ElMessage.error('签署失败')
  }
}

const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消该合约吗？', '提示', { type: 'warning' })
    const res = await contractApi.cancel(row.id, '管理员取消')
    if (res.code === 200) {
      ElMessage.success('取消成功')
      loadContracts()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

onMounted(loadContracts)
</script>