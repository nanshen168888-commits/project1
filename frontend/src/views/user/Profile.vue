<template>
  <el-card>
    <template #header>个人信息</template>
    <el-descriptions :column="2" border>
      <el-descriptions-item label="用户ID">{{ userStore.userInfo?.userId || '-' }}</el-descriptions-item>
      <el-descriptions-item label="用户名">{{ userStore.userInfo?.username || '-' }}</el-descriptions-item>
      <el-descriptions-item label="真实姓名">{{ userStore.userInfo?.realName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="邮箱">{{ userStore.userInfo?.email || '-' }}</el-descriptions-item>
      <el-descriptions-item label="手机号">{{ userStore.userInfo?.phone || '-' }}</el-descriptions-item>
      <el-descriptions-item label="角色">普通用户</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script setup>
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
</script>