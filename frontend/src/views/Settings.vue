<template>
  <div>
    <el-card>
      <template #header>系统信息</template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Java版本">{{ sysInfo.javaVersion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作系统">{{ sysInfo.osName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="系统版本">{{ sysInfo.osVersion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="CPU核心数">{{ sysInfo.availableProcessors || '-' }}</el-descriptions-item>
        <el-descriptions-item label="总内存">{{ sysInfo.totalMemory || '-' }} MB</el-descriptions-item>
        <el-descriptions-item label="可用内存">{{ sysInfo.freeMemory || '-' }} MB</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top:20px">
      <template #header>
        <span>系统配置</span>
        <el-button size="small" style="float:right" @click="loadConfigs">刷新</el-button>
      </template>
      <el-table :data="configs" stripe>
        <el-table-column prop="configKey" label="配置键" width="200" />
        <el-table-column prop="configValue" label="配置值" />
        <el-table-column prop="configGroup" label="分组" width="120" />
        <el-table-column prop="description" label="描述" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { systemApi } from '@/api/system'

const sysInfo = ref({})
const configs = ref([])

const loadSystemInfo = async () => {
  try {
    const res = await systemApi.stats()
    if (res.code === 200) {
      sysInfo.value = res.data || {}
    }
  } catch (e) {
    ElMessage.error('加载系统信息失败')
  }
}

const loadConfigs = async () => {
  try {
    const res = await systemApi.configList()
    if (res.code === 200 && res.data) {
      configs.value = res.data.list || []
    }
  } catch (e) {
    ElMessage.error('加载配置失败')
  }
}

onMounted(() => {
  loadSystemInfo()
  loadConfigs()
})
</script>