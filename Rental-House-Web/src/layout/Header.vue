<template>
  <div>
    <header class="header">
      <div class="header-left">
        <el-button text @click="appStore.toggleSidebar" style="font-size: 20px; color: var(--text-primary)">
          <el-icon :size="20"><Fold v-if="!appStore.sidebarCollapsed" /><Expand v-else /></el-icon>
        </el-button>
        <el-breadcrumb separator="/" style="margin-left: 16px">
          <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="header-right">
        <el-tooltip content="主题切换">
          <el-button text @click="appStore.toggleTheme" style="font-size: 18px">
            <el-icon :size="20"><MoonNight v-if="appStore.theme === 'light'" /><Sunny v-else /></el-icon>
          </el-button>
        </el-tooltip>
        <el-badge :value="unreadCount" :hidden="unreadCount===0" :max="99" class="notify-badge">
          <el-button text style="font-size:18px;position:relative" @click="router.push('/notify')">
            <el-icon :size="20"><Bell /></el-icon>
          </el-button>
        </el-badge>
      <el-dropdown trigger="click" @command="handleCommand">
          <span class="user-dropdown">
            <el-avatar :size="32" icon="UserFilled" style="background: #409eff" />
            <span class="username">{{ userStore.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>
    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form ref="formRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword"><el-input v-model="pwdForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码" prop="newPassword"><el-input v-model="pwdForm.newPassword" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" @click="changePwd">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/auth'
import request from '@/api/request'

const route = useRoute()
const fetchUnread = async () => { try { const r = await request.get('/notify/unread-count'); unreadCount.value = r.data || 0 } catch {} }
const unreadCount = ref(0)
onMounted(fetchUnread)
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const pwdVisible = ref(false)
const formRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '' })
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码' }],
  newPassword: [{ required: true, message: '请输入新密码' }, { min: 6, message: '至少6位' }]
}

const handleCommand = cmd => {
  if (cmd === 'password') pwdVisible.value = true
  else if (cmd === 'logout') { userStore.logout(); router.push('/login') }
}

const changePwd = async () => {
  const valid = await formRef.value?.validate().catch(() => {})
  if (!valid) return
  await changePassword(pwdForm)
  ElMessage.success('密码修改成功')
  pwdVisible.value = false
}
</script>

<style scoped>
.header {
  height: var(--header-height);
  background: var(--bg-header);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: var(--shadow-sm);
}
.header-left { display: flex; align-items: center; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-dropdown { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.username { font-size: 14px; color: var(--text-primary); }
</style>
