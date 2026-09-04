<template>
  <div class="layout-container" :class="{ collapsed: appStore.sidebarCollapsed }">
    <Sidebar />
    <div class="layout-main">
      <Header />
      <div class="app-container">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAppStore } from '@/stores/app'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
const appStore = useAppStore()
</script>

<style scoped>
.layout-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}
.layout-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: auto;
  margin-left: var(--sidebar-width);
  transition: margin-left 0.3s;
}
.collapsed .layout-main {
  margin-left: var(--sidebar-collapsed-width);
}
</style>
