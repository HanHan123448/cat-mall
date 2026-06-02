import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: () => import('@/components/AdminLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'DataAnalysis' }
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('@/views/product/list.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'products/edit/:id?',
        name: 'ProductEdit',
        component: () => import('@/views/product/edit.vue'),
        meta: { title: '商品编辑', icon: 'Goods', hidden: true }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/category/list.vue'),
        meta: { title: '分类管理', icon: 'Grid' }
      },
      {
        path: 'brands',
        name: 'Brands',
        component: () => import('@/views/brand/list.vue'),
        meta: { title: '品牌管理', icon: 'Medal' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/order/list.vue'),
        meta: { title: '订单管理', icon: 'Document' }
      },
      {
        path: 'orders/:id',
        name: 'OrderDetail',
        component: () => import('@/views/order/detail.vue'),
        meta: { title: '订单详情', icon: 'Document', hidden: true }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/list.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'banners',
        name: 'Banners',
        component: () => import('@/views/banner/list.vue'),
        meta: { title: '轮播图管理', icon: 'Picture' }
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('@/views/announcement/list.vue'),
        meta: { title: '公告管理', icon: 'ChatLineSquare' }
      },
      {
        path: 'points',
        name: 'Points',
        component: () => import('@/views/points/list.vue'),
        meta: { title: '积分商城', icon: 'Present' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 猫猫商城管理后台` : '猫猫商城管理后台'

  const token = localStorage.getItem('admin_token')
  if (to.meta.noAuth) {
    next()
  } else if (!token) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
