import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'

/**
 * 路由配置
 * 定义系统所有页面路由，包含权限控制和动态菜单
 */

// 布局组件
const Layout = () => import('@/views/layout/Layout.vue')

// 静态路由表
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '用户登录', noAuth: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '用户注册', noAuth: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '系统首页' }
      },
      // 系统管理模块
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('@/views/system/User.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('@/views/system/Role.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('@/views/system/Menu.vue'),
        meta: { title: '菜单管理' }
      },
      // 课程管理模块
      {
        path: 'course/list',
        name: 'CourseList',
        component: () => import('@/views/course/CourseList.vue'),
        meta: { title: '课程列表' }
      },
      {
        path: 'course/my',
        name: 'MyCourse',
        component: () => import('@/views/course/MyCourse.vue'),
        meta: { title: '我的课程' }
      },
      // 作业管理模块
      {
        path: 'assignment/list',
        name: 'AssignmentList',
        component: () => import('@/views/assignment/AssignmentList.vue'),
        meta: { title: '作业列表' }
      },
      {
        path: 'assignment/submit',
        name: 'SubmitList',
        component: () => import('@/views/assignment/SubmitList.vue'),
        meta: { title: '提交管理' }
      },
      // 成绩管理模块
      {
        path: 'grade/list',
        name: 'GradeList',
        component: () => import('@/views/grade/GradeList.vue'),
        meta: { title: '成绩列表' }
      },
      {
        path: 'grade/statistics',
        name: 'GradeStatistics',
        component: () => import('@/views/grade/Statistics.vue'),
        meta: { title: '成绩统计' }
      },
      // 抄袭检测模块
      {
        path: 'detection/task',
        name: 'DetectionTask',
        component: () => import('@/views/detection/TaskList.vue'),
        meta: { title: '检测任务' }
      },
      {
        path: 'detection/report',
        name: 'DetectionReport',
        component: () => import('@/views/detection/ReportList.vue'),
        meta: { title: '检测报告' }
      },
      // 个人中心
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局前置守卫
 * 检查登录状态，未登录时重定向到登录页
 */
router.beforeEach((to, from, next) => {
  // 开启顶部进度条
  NProgress.start()

  const token = localStorage.getItem('token')

  // 无需认证的页面直接放行
  if (to.meta.noAuth) {
    // 已登录用户访问登录页时重定向到首页
    if (token && (to.path === '/login' || to.path === '/register')) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  // 需要认证但未登录，跳转登录页
  if (!token) {
    next({ path: '/login', replace: true })
    return
  }

  next()
})

/**
 * 全局后置守卫
 * 关闭进度条
 */
router.afterEach(() => {
  NProgress.done()
})

export default router
