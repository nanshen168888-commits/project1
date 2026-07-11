<template>
  <div>
    <el-card>
      <template #header>
        <span>⚙️ 系统设置</span>
      </template>

      <!-- 币种 -->
      <el-form label-width="120px">
        <el-form-item label="币种">
          <el-select v-model="settings.currency" placeholder="选择币种" style="width:200px;">
            <el-option label="USDT" value="USDT" />
            <el-option label="BTC" value="BTC" />
            <el-option label="ETH" value="ETH" />
          </el-select>
        </el-form-item>

        <!-- 存款地址 -->
        <el-form-item label="存款地址">
          <el-input v-model="settings.depositAddress" placeholder="请输入存款地址" style="width:400px;" />
        </el-form-item>

        <!-- TRC20 -->
        <el-form-item label="TRC20">
          <el-input v-model="settings.trc20" placeholder="请输入TRC20地址" style="width:400px;" />
        </el-form-item>

        <!-- ERC20 -->
        <el-form-item label="ERC20">
          <el-input v-model="settings.erc20" placeholder="请输入ERC20地址" style="width:400px;" />
        </el-form-item>

        <!-- 提现手续费 -->
        <el-form-item label="提现手续费">
          <el-input-number v-model="settings.withdrawFee" :min="0" :precision="2" />
          <span style="margin-left:8px;">%</span>
        </el-form-item>

        <!-- 最低提现 -->
        <el-form-item label="最低提现">
          <el-input-number v-model="settings.minWithdraw" :min="0" :precision="2" />
          <span style="margin-left:8px;">USDT</span>
        </el-form-item>

        <!-- 杠杆管理 -->
        <el-form-item label="杠杆配置">
          <div class="leverage-tags">
            <el-tag
                v-for="item in settings.leverages"
                :key="item"
                closable
                @close="removeLeverage(item)"
                style="margin:4px;"
            >
              {{ item }}x
            </el-tag>
            <el-input
                v-model="newLeverage"
                placeholder="输入杠杆"
                style="width:100px;margin-left:8px;"
                @keyup.enter="addLeverage"
            />
            <el-button size="small" @click="addLeverage">添加</el-button>
          </div>
        </el-form-item>

        <!-- 币种管理 -->
        <el-form-item label="交易币种">
          <div class="currency-tags">
            <el-tag
                v-for="item in settings.currencies"
                :key="item"
                closable
                @close="removeCurrency(item)"
                style="margin:4px;"
            >
              {{ item }}
            </el-tag>
            <el-input
                v-model="newCurrency"
                placeholder="输入币种"
                style="width:120px;margin-left:8px;"
                @keyup.enter="addCurrency"
            />
            <el-button size="small" @click="addCurrency">添加</el-button>
          </div>
        </el-form-item>

        <!-- 保存 -->
        <el-form-item>
          <el-button type="primary" @click="saveSettings">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const newLeverage = ref('')
const newCurrency = ref('')

const settings = reactive({
  currency: 'USDT',
  depositAddress: '0x1234567890abcdef1234567890abcdef12345678',
  trc20: 'TRC20: 0x1234567890abcdef1234567890abcdef12345678',
  erc20: 'ERC20: 0xabcdef1234567890abcdef1234567890abcdef12',
  withdrawFee: 0.5,
  minWithdraw: 10,
  leverages: [1, 5, 10, 20, 50, 100],
  currencies: ['BTC/USDT', 'ETH/USDT', 'XRP/USDT', 'SOL/USDT']
})

const addLeverage = () => {
  const val = parseInt(newLeverage.value)
  if (!val || settings.leverages.includes(val)) {
    ElMessage.warning('请输入有效的杠杆，或该杠杆已存在')
    return
  }
  settings.leverages.push(val)
  settings.leverages.sort((a, b) => a - b)
  newLeverage.value = ''
  ElMessage.success('杠杆添加成功')
}

const removeLeverage = (item) => {
  settings.leverages = settings.leverages.filter(l => l !== item)
  ElMessage.success('杠杆删除成功')
}

const addCurrency = () => {
  const val = newCurrency.value.trim()
  if (!val || settings.currencies.includes(val)) {
    ElMessage.warning('请输入有效的币种，或该币种已存在')
    return
  }
  settings.currencies.push(val)
  newCurrency.value = ''
  ElMessage.success('币种添加成功')
}

const removeCurrency = (item) => {
  settings.currencies = settings.currencies.filter(c => c !== item)
  ElMessage.success('币种删除成功')
}

const saveSettings = () => {
  ElMessage.success('设置保存成功')
}
</script>

<style scoped>
.leverage-tags,
.currency-tags {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
}
</style>