import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '仪表盘' }
  },
  {
    path: '/nurse',
    name: 'Nurse',
    component: () => import('@/views/Nurse.vue'),
    meta: { title: '护士管理' }
  },
  {
    path: '/schedule',
    name: 'Schedule',
    component: () => import('@/views/Schedule.vue'),
    meta: { title: '排班管理' }
  },
  {
    path: '/attendance',
    name: 'Attendance',
    component: () => import('@/views/Attendance.vue'),
    meta: { title: '考勤管理' }
  },
  {
    path: '/salary',
    name: 'Salary',
    component: () => import('@/views/Salary.vue'),
    meta: { title: '薪资管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title + ' - 护士智能排班系统'
  next()
})

export default router
