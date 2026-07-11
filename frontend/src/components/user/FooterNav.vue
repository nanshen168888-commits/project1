<template>
  <div class="footer-nav">
    <div
        v-for="item in navItems"
        :key="item.path"
        class="nav-item"
        :class="{ active: currentPath === item.path }"
        @click="goTo(item.path)"
    >
      <span class="nav-icon">{{ item.icon }}</span>
      <span class="nav-label">{{ item.label }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

const currentPath = computed(() => route.path)

const navItems = [
  { path: '/user', label: '首页', icon: '🏠' },
  { path: '/user/market', label: '市场', icon: '📊' },
  { path: '/user/contracts', label: '合约', icon: '📈' },
  { path: '/user/history', label: '历史', icon: '📜' },
  { path: '/user/assets', label: '资产', icon: '💼' }
]

const goTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.footer-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  background: #fff;
  border-top: 1px solid #e8e8e8;
  padding: 8px 0 env(safe-area-inset-bottom);
  z-index: 100;
}
.nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 0;
  cursor: pointer;
  color: #999;
  transition: color 0.2s;
}
.nav-item.active {
  color: #409EFF;
}
.nav-icon { font-size: 22px; }
.nav-label { font-size: 11px; margin-top: 2px; }
</style>