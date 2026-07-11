<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="4" v-for="item in stats" :key="item.label">
        <el-card shadow="hover">
          <div class="stat-item">
            <div class="stat-number">{{ item.value }}</div>
            <div class="stat-label">{{ item.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const stats = ref([
  { label: '用户数量', value: '1,234' },
  { label: '今日新增', value: '56' },
  { label: '充值请求数量', value: '12' },
  { label: '提现请求数量', value: '8' },
  { label: 'KYC请求数量', value: '5' }
])
</script>

<style scoped>
.stat-item {
  text-align: center;
  padding: 10px 0;
}
.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}
.stat-label {
  color: #999;
  font-size: 14px;
  margin-top: 4px;
}
</style>