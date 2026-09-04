<template>
  <div class="sidebar" :class="{ collapsed: appStore.sidebarCollapsed }">
    <div class="logo" @click="router.push('/dashboard')">
      <el-icon :size="28" color="#409eff"><House /></el-icon>
      <span v-show="!appStore.sidebarCollapsed" class="logo-text">租房管理</span>
    </div>
    <el-scrollbar class="sidebar-menu">
      <el-menu
        :default-active="route.path"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="var(--text-secondary)"
        active-text-color="#409eff"
        router
      >
        <template v-for="item in menus" :key="item.path">
          <el-sub-menu v-if="item.children && item.children.length" :index="menuIndex(item.path)">
            <template #title>
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.menuName }}</span>
            </template>
            <el-menu-item v-for="child in item.children" :key="child.path" :index="menuIndex(child.path)">
              <el-icon><component :is="child.icon" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="menuIndex(item.path)">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { getCurrentMenus } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const menus = ref([])

const menuIndex = path => {
  if (!path) return '/'
  const normalized = String(path).replace(/^\/+/, '')
  return '/' + normalized
}

const loadMenus = async () => {
  try {
    const res = await getCurrentMenus()
    menus.value = res.data || []
  } catch { menus.value = [] }
}
loadMenus()
watch(() => appStore.sidebarCollapsed, () => setTimeout(loadMenus, 100))
</script>

<style scoped>
.sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: var(--sidebar-width);
  background: var(--bg-sidebar);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  border-right: 1px solid var(--border-color);
}
.sidebar.collapsed { width: var(--sidebar-collapsed-width); }
.logo {
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  cursor: pointer;
  background: var(--logo-bg);
  border-bottom: 1px solid var(--border-color);
}
.logo-text {
  font-size: 16px;
  font-weight: 600;
  color: #e5eaf3;
  white-space: nowrap;
}
.sidebar-menu {
  flex: 1;
  overflow-y: auto;
}
.el-menu { border-right: none !important; }
</style>
