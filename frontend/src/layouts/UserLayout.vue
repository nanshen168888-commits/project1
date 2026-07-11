<template>
  <div class="user-layout">
    <!-- ===== 顶部栏 ===== -->
    <div class="top-bar">
      <div class="top-bar-right">
        <button class="lang-btn" @click="toggleLang">
          {{ currentLang === 'zh' ? '🇨🇳 中文' : '🇬🇧 English' }}
        </button>
        <button class="service-btn" @click="openService">💬 客服</button>
      </div>
    </div>

    <!-- ===== 主内容 ===== -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- ===== 底部导航（5个按钮） ===== -->
    <FooterNav />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import FooterNav from '@/components/user/FooterNav.vue'

const currentLang = ref('zh')

const toggleLang = () => {
  currentLang.value = currentLang.value === 'zh' ? 'en' : 'zh'
  ElMessage.success(`切换至 ${currentLang.value === 'zh' ? '中文' : 'English'}`)
}

const openService = () => {
  ElMessage.info('客服功能开发中')
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  padding-bottom: 70px;
  background: #f5f7fa;
}

.top-bar {
  background: #fff;
  padding: 8px 16px;
  display: flex;
  justify-content: flex-end;
  border-bottom: 1px solid #e8e8e8;
}
.top-bar-right {
  display: flex;
  gap: 12px;
}
.lang-btn,
.service-btn {
  background: transparent;
  border: none;
  font-size: 13px;
  cursor: pointer;
  color: #666;
  padding: 4px 8px;
}
.lang-btn:hover,
.service-btn:hover {
  color: #409EFF;
}

.main-content {
  padding-bottom: 8px;
}
</style>