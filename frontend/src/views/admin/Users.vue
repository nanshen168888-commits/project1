<template>
  <div>
    <el-card>
      <template #header>
        <span>用户管理</span>
      </template>

      <el-table :data="users" stripe>
        <el-table-column prop="uid" label="用户UID" width="120" />

        <el-table-column prop="email" label="账户信息" width="200" />

        <el-table-column prop="totalRecharge" label="总充值" width="120">
          <template #default="{ row }">
            ${{ formatMoney(row.totalRecharge) }}
          </template>
        </el-table-column>


        <el-table-column prop="netProfit" label="净利润" width="120">
          <template #default="{ row }">
            <span :style="{ color: getProfitColor(row.netProfit) }">
              ${{ formatMoney(row.netProfit) }}
            </span>
          </template>
        </el-table-column>


        <el-table-column prop="totalAssets" label="总资产(USDT)" width="140">
          <template #default="{ row }">
            ${{ formatMoney(row.totalAssets) }}
          </template>
        </el-table-column>


        <el-table-column label="操作" width="320">
          <template #default="{ row }">

            <el-button
                size="small"
                type="danger"
                @click="handleDelete(row)"
            >
              删除
            </el-button>


            <el-button
                size="small"
                type="warning"
                @click="handleDisable(row)"
            >
              禁用
            </el-button>


            <el-button
                size="small"
                @click="handleFreeze(row)"
            >
              冻结天数
            </el-button>


            <el-button
                size="small"
                type="info"
                @click="handleReason(row)"
            >
              原因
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


// 临时测试数据
// 后续这里替换成后端接口
const users = ref([
  {
    uid: '10001',
    email: 'user1@example.com',
    totalRecharge: 5000,
    netProfit: 1200,
    totalAssets: 6200
  },
  {
    uid: '10002',
    email: 'user2@example.com',
    totalRecharge: 2000,
    netProfit: -300,
    totalAssets: 1700
  },
  {
    uid: '10003',
    email: 'user3@example.com',
    totalRecharge: 8000,
    netProfit: 2500,
    totalAssets: 10500
  }
])


// 金额格式化
const formatMoney = (value) => {
  return Number(value || 0).toFixed(2)
}


// 盈亏颜色
const getProfitColor = (value) => {
  return Number(value || 0) >= 0
      ? '#67C23A'
      : '#F56C6C'
}


// 删除用户
const handleDelete = (row) => {
  ElMessage.success(`删除用户 ${row.uid} 成功`)
}


// 禁用用户
const handleDisable = (row) => {
  ElMessage.success(`禁用用户 ${row.uid} 成功`)
}


// 冻结用户
const handleFreeze = (row) => {
  ElMessage.success(`冻结用户 ${row.uid} 3天`)
}


// 查看原因
const handleReason = (row) => {
  ElMessage.info(`用户 ${row.uid} 原因：违规操作`)
}

</script>