<template>
  <el-card>
    <template #header>KYC 认证</template>

    <!-- 已提交状态 -->
    <div v-if="kycStatus" class="kyc-status">
      <el-result
          :icon="kycStatus.status === 'APPROVED' ? 'success' : kycStatus.status === 'REJECTED' ? 'error' : 'warning'"
          :title="getStatusLabel(kycStatus.status)"
          :sub-title="kycStatus.status === 'APPROVED' ? '您的KYC认证已通过' : kycStatus.status === 'REJECTED' ? kycStatus.rejectReason || '认证被拒绝' : '您的KYC正在审核中，请耐心等待'"
      />
      <div v-if="kycStatus.status === 'REJECTED'" style="text-align:center;margin-top:20px">
        <el-button type="primary" @click="resetKyc">重新提交</el-button>
      </div>
    </div>

    <!-- 提交表单 -->
    <div v-else>
      <el-alert type="info" :closable="false" style="margin-bottom:20px">
        请填写真实信息，审核通过后即可使用全部功能
      </el-alert>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCardNo">
          <el-input v-model="form.idCardNo" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="国籍" prop="country">
          <el-input v-model="form.country" placeholder="请输入国籍" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio label="MALE">男</el-radio>
            <el-radio label="FEMALE">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker v-model="form.birthDate" type="date" placeholder="选择日期" style="width:100%" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submitKyc">提交认证</el-button>
        </el-form-item>
      </el-form>
    </div>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { kycApi } from '@/api/kyc'

const userStore = useUserStore()
const formRef = ref()
const submitting = ref(false)
const kycStatus = ref(null)

const form = reactive({
  realName: '',
  idCardNo: '',
  country: '中国',
  gender: 'MALE',
  birthDate: '',
  address: ''
})

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCardNo: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
  ]
}

const getStatusLabel = (status) => {
  const map = { 'PENDING': '审核中', 'APPROVED': '已通过', 'REJECTED': '已拒绝' }
  return map[status] || status
}

const loadKycStatus = async () => {
  const userId = userStore.userInfo?.userId
  if (!userId) return
  try {
    const res = await kycApi.status(userId)
    if (res.code === 200 && res.data) {
      kycStatus.value = res.data
    }
  } catch (e) {}
}

const submitKyc = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res = await kycApi.submit({
        userId: userStore.userInfo?.userId,
        ...form
      })
      if (res.code === 200) {
        ElMessage.success('提交成功，请等待审核')
        loadKycStatus()
      } else {
        ElMessage.error(res.message || '提交失败')
      }
    } catch (e) {
      ElMessage.error('提交失败')
    } finally {
      submitting.value = false
    }
  })
}

const resetKyc = () => {
  kycStatus.value = null
}

onMounted(loadKycStatus)
</script>

<style scoped>
.kyc-status {
  padding: 40px 0;
}
</style>