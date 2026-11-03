import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [      { path: 'house/building', name: 'Building', component: () => import('@/views/house/building/index.vue'), meta: { title: '楼栋管理', icon: 'OfficeBuilding' } },      { path: 'stats', name: 'Stats', component: () => import('@/views/stats/index.vue'), meta: { title: '统计与报表', icon: 'DataAnalysis' } },
      { path: 'notify', name: 'Notify', component: () => import('@/views/notify/index.vue'), meta: { title: '提醒与通知', icon: 'Bell' } },
      { path: 'fee', name: 'Fee', component: () => import('@/views/fee/index.vue'), meta: { title: '费用管理', icon: 'Coin' } },
      { path: 'bill', name: 'Bill', component: () => import('@/views/bill/index.vue'), meta: { title: '收租与账单管理', icon: 'Wallet' } },
      { path: 'contract', name: 'Contract', component: () => import('@/views/contract/index.vue'), meta: { title: '合同管理', icon: 'Document' } },
      { path: 'tenant', name: 'Tenant', component: () => import('@/views/tenant/index.vue'), meta: { title: '租客管理', icon: 'User' } },
      { path: 'repair', name: 'Repair', component: () => import('@/views/repair/index.vue'), meta: { title: '报修与工单管理', icon: 'Service' } },

      { path: 'house/room', name: 'Room', component: () => import('@/views/house/room/index.vue'), meta: { title: '房间管理', icon: 'Key' } },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/dashboard/index.vue'), meta: { title: '工作台', icon: 'Odometer' } },
      { path: 'system/user', name: 'User', component: () => import('@/views/system/user/index.vue'), meta: { title: '用户管理', icon: 'UserFilled' } },
      { path: 'system/role', name: 'Role', component: () => import('@/views/system/role/index.vue'), meta: { title: '角色管理', icon: 'Avatar' } },
      { path: 'system/menu', name: 'Menu', component: () => import('@/views/system/menu/index.vue'), meta: { title: '菜单管理', icon: 'Menu' } },
      { path: 'system/dict', name: 'Dict', component: () => import('@/views/system/dict/index.vue'), meta: { title: '字典管理', icon: 'Collection' } },
      { path: 'system/config', name: 'Config', component: () => import('@/views/system/config/index.vue'), meta: { title: '系统配置', icon: 'Tools' } },
      { path: 'system/notice', name: 'Notice', component: () => import('@/views/system/notice/index.vue'), meta: { title: '通知公告', icon: 'ChatLineRound' } },
      { path: 'system/log/login', name: 'LoginLog', component: () => import('@/views/system/log/login.vue'), meta: { title: '登录日志', icon: 'Monitor' } },      { path: 'system', name: 'SystemConfig', component: () => import('@/views/system/index/index.vue'), meta: { title: '系统配置', icon: 'Setting' } },
      { path: 'system/backup', name: 'Backup', component: () => import('@/views/system/backup/index.vue'), meta: { title: '数据备份', icon: 'FolderChecked' } },
      { path: 'system/log/oper', name: 'OperLog', component: () => import('@/views/system/log/oper.vue'), meta: { title: '操作日志', icon: 'EditPen' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(import.meta.env.BASE_URL), routes })

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.noAuth) { next(); return }
  if (!token) { next('/login'); return }
  next()
})

export default router
