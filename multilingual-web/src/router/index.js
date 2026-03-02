import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/layout/index.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      // 🌟 1. 这是主骨架路由
      path: '/',
      component: Layout,
      children: [
        {
          // 首页
          path: '', 
          name: 'Home',
          component: () => import('@/views/home/index.vue')
        },
        // 商品详情
        {
          path: 'goods/:id', // 注意这里去掉前面的斜杠
          name: 'GoodsDetail',
          component: () => import('@/views/goods/detail.vue')
        },
        // 购物车
        {
          path: 'cart',
          name: 'Cart',
          component: () => import('@/views/cart/index.vue')
        },
        // 订单确认
        {
          path: 'order/confirm',
          name: 'OrderConfirm',
          component: () => import('@/views/order/confirm.vue')
        },
        // 订单列表
        {
          path: 'order/list',
          name: 'OrderList',
          component: () => import('@/views/order/list.vue')
        },
        // 订单详情
        {
          path: 'order/detail/:id',
          name: 'OrderDetail',
          component: () => import('@/views/order/detail.vue')
        },
        // 搜索页
        {
          path: 'search',
          name: 'Search',
          component: () => import('@/views/search/index.vue')
        },
        // 个人中心
        {
          path: 'user/profile', 
          name: 'UserProfile',
          component: () => import('@/views/user/profile.vue'),
          meta: { title: '个人中心', requireAuth: true }
        }
      ]
    },
    // 登录注册页不需要 Layout
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/login/index.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/register/index.vue')
    }
  ]
})

export default router