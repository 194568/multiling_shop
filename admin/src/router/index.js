import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: {
      requiresAuth: false
    }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/HomeView.vue'),
    meta: {
      requiresAuth: true
    },
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '首页' }
      },
      // 用户管理
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/admin/AdminList.vue'),
        meta: { title: '管理员管理' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/role/RoleList.vue'),
        meta: { title: '角色管理' }
      },
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('@/views/permission/PermissionList.vue'),
        meta: { title: '权限管理' }
      },
      // 商品管理
      {
        path: 'product/brand',
        name: 'Brand',
        component: () => import('@/views/product/BrandList.vue'),
        meta: { title: '品牌管理' }
      },
      {
        path: 'product/productType',
        name: 'ProductType',
        component: () => import('@/views/product/ProductTypeList.vue'),
        meta: { title: '商品类型管理' }
      },
      {
        path: 'product/specification',
        name: 'Specification',
        component: () => import('@/views/product/SpecificationList.vue'),
        meta: { title: '商品规格管理' }
      },
      {
        path: 'product/list',
        name: 'Goods',
        component: () => import('@/views/product/GoodsList.vue'),
        meta: { title: '商品管理' }
      },
      {
        path: 'product/seckill',
        name: 'Seckill',
        component: () => import('@/views/product/SeckillList.vue'),
        meta: { title: '秒杀商品管理' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('satoken')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

export default router
