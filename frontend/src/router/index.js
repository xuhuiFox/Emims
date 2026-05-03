import { createRouter, createWebHashHistory } from 'vue-router'
import { getToken } from '../utils'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../views/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('../views/dashboard/index.vue'),
        meta: { title: '工作台' }
      },
      // Lab Analysis
      {
        path: 'lab/result',
        name: 'LabResult',
        component: () => import('../views/lab/result/index.vue'),
        meta: { title: '检测结果' }
      },
      {
        path: 'lab/qc',
        name: 'LabQc',
        component: () => import('../views/lab/qc/index.vue'),
        meta: { title: '质控记录' }
      },
      {
        path: 'lab/report',
        name: 'LabReport',
        component: () => import('../views/lab/report/index.vue'),
        meta: { title: '报告管理' }
      },
      // Sample Management
      {
        path: 'sample/task',
        name: 'SampleTask',
        component: () => import('../views/sample/task/index.vue'),
        meta: { title: '采样任务' }
      },
      {
        path: 'sample/record',
        name: 'SampleRecord',
        component: () => import('../views/sample/record/index.vue'),
        meta: { title: '样品登记' }
      },
      {
        path: 'sample/transfer',
        name: 'SampleTransfer',
        component: () => import('../views/sample/transfer/index.vue'),
        meta: { title: '样品流转' }
      },
      // Base Data
      {
        path: 'base/customer',
        name: 'BaseCustomer',
        component: () => import('../views/base/customer/index.vue'),
        meta: { title: '客户管理' }
      },
      {
        path: 'base/point',
        name: 'BasePoint',
        component: () => import('../views/base/point/index.vue'),
        meta: { title: '监测点位' }
      },
      {
        path: 'base/item',
        name: 'BaseItem',
        component: () => import('../views/base/item/index.vue'),
        meta: { title: '监测项目' }
      },
      {
        path: 'base/standard',
        name: 'BaseStandard',
        component: () => import('../views/base/standard/index.vue'),
        meta: { title: '标准限值' }
      },
      // System Management
      {
        path: 'system/user',
        name: 'SystemUser',
        component: () => import('../views/system/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'system/role',
        name: 'SystemRole',
        component: () => import('../views/system/role/index.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'system/menu',
        name: 'SystemMenu',
        component: () => import('../views/system/menu/index.vue'),
        meta: { title: '菜单管理' }
      },
      {
        path: 'system/dict',
        name: 'SystemDict',
        component: () => import('../views/system/dict/index.vue'),
        meta: { title: '数据字典' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 环境监测管理系统` : '环境监测管理系统'
  const token = getToken()
  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
