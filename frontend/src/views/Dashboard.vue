<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in stats" :key="item.label">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-icon" :style="{ background: item.color }">
              <el-icon :size="24"><component :is="item.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>欢迎使用数字资产平台后台管理系统</span>
          </template>
          <div style="padding:20px;text-align:center">
            <h2>欢迎回来，{{ userStore.userInfo?.realName || '管理员' }}！</h2>
            <p style="color:#999;margin-top:10px">系统运行正常，所有服务可用</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const stats = ref([
  { label: '总用户', value: '1,234', icon: 'User', color: '#409EFF' },
  { label: '总钱包', value: '567', icon: 'Wallet', color: '#67C23A' },
  { label: '总合约', value: '89', icon: 'Document', color: '#E6A23C' },
  { label: '待审核KYC', value: '12', icon: 'UserFilled', color: '#F56C6C' }
])
</script>

<style scoped>
.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
}
.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}
.stat-label {
  font-size: 14px;
  color: #999;
}
</style>
