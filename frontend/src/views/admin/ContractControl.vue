<template>
  <div>
    <el-card>
      <template #header>
        <span>📈 币种涨跌控制</span>
      </template>
      <el-form :inline="true">
        <el-form-item label="币种">
          <el-select v-model="selectedSymbol" placeholder="选择币种">
            <el-option v-for="item in currencies" :key="item.symbol" :label="item.symbol" :value="item.symbol" />
          </el-select>
        </el-form-item>
        <el-form-item label="涨跌">
          <el-input-number v-model="changePercent" :min="-10" :max="10" :step="0.1" />
          <span style="margin-left:8px;">%</span>
        </el-form-item>
        <el-form-item label="持续分钟">
          <el-input-number v-model="durationMinutes" :min="1" :max="60" />
          <span style="margin-left:8px;">分钟</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyChange">应用</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top:20px">
      <template #header>
        <span>🪙 币种交易状态</span>
      </template>
      <el-table :data="currencies" stripe>
        <el-table-column prop="symbol" label="币种" width="150" />
        <el-table-column prop="status" label="交易状态" width="150">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
              {{ row.status === 'active' ? '🟢 可交易' : '🔴 暂停' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button
                size="small"
                :type="row.status === 'active' ? 'danger' : 'success'"
                @click="toggleStatus(row)"
            >
              {{ row.status === 'active' ? '暂停' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const selectedSymbol = ref('BTC/USDT')
const changePercent = ref(0.5)
const durationMinutes = ref(5)

const currencies = ref([
  { symbol: 'BTC/USDT', status: 'active' },
  { symbol: 'ETH/USDT', status: 'active' },
  { symbol: 'XRP/USDT', status: 'active' },
  { symbol: 'SOL/USDT', status: 'paused' }
])

const applyChange = () => {
  const target = currencies.value.find(c => c.symbol === selectedSymbol.value)
  if (!target) {
    ElMessage.warning('请选择有效的币种')
    return
  }
  ElMessage.success(`${selectedSymbol.value} 涨跌 ${changePercent.value}%，持续 ${durationMinutes.value} 分钟`)
  // 更新价格显示
}

const toggleStatus = (row) => {
  row.status = row.status === 'active' ? 'paused' : 'active'
  ElMessage.success(`${row.symbol} ${row.status === 'active' ? '启用' : '暂停'}成功`)
  // 这里调用 API 同步到后端
}
</script>