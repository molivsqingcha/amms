import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页概览', icon: 'House' }
      },
      {
        path: 'machine',
        name: 'Machine',
        component: () => import('@/views/machine/index.vue'),
        meta: { title: '农机管理', icon: 'SetUp' }
      },
      {
        path: 'reservation',
        name: 'Reservation',
        component: () => import('@/views/reservation/index.vue'),
        meta: { title: '预约管理', icon: 'Calendar' }
      },
      {
        path: 'reservation/board',
        name: 'ReservationBoard',
        component: () => import('@/views/reservation/board.vue'),
        meta: { title: '调度看板', icon: 'DataBoard' }
      },
      {
        path: 'work-record',
        name: 'WorkRecord',
        component: () => import('@/views/workRecord/index.vue'),
        meta: { title: '作业记录', icon: 'Document' }
      },
      {
        path: 'maintenance/alerts',
        name: 'MaintenanceAlert',
        component: () => import('@/views/maintenance/alerts.vue'),
        meta: { title: '维护预警', icon: 'Warning' }
      },
      {
        path: 'maintenance/repairs',
        name: 'RepairRecord',
        component: () => import('@/views/maintenance/repairs.vue'),
        meta: { title: '维修记录', icon: 'Tools' }
      },
      {
        path: 'parts',
        name: 'Parts',
        component: () => import('@/views/parts/index.vue'),
        meta: { title: '配件库存', icon: 'Box' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/message/index.vue'),
        meta: { title: '消息中心', icon: 'Message' }
      },
      {
        path: 'system/users',
        name: 'SystemUser',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = getToken()
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
