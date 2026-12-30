import { createRouter, createWebHistory } from 'vue-router'

import StoreLayout from '../layouts/StoreLayout.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import { authState, loadCurrentUser } from '../stores/auth'

const routes = [
  {
    path: '/',
    component: StoreLayout,
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('../views/HomeView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'products',
        name: 'products',
        component: () => import('../views/ProductListView.vue'),
        meta: { title: '商品列表', requiresAuth: false }
      },
      {
        path: 'products/:id',
        name: 'product-detail',
        component: () => import('../views/ProductDetailView.vue'),
        meta: { title: '商品详情', requiresAuth: false }
      },
      {
        path: 'cart',
        name: 'cart',
        component: () => import('../views/CartView.vue'),
        meta: { title: '购物车', requiresAuth: true }
      },
      {
        path: 'checkout',
        name: 'checkout',
        component: () => import('../views/CheckoutView.vue'),
        meta: { title: '结算', requiresAuth: true }
      },
      {
        path: 'pay/:orderNo',
        name: 'pay',
        component: () => import('../views/PayView.vue'),
        meta: { title: '支付', requiresAuth: true }
      },
      {
        path: 'orders',
        name: 'orders',
        component: () => import('../views/OrdersView.vue'),
        meta: { title: '我的订单', requiresAuth: true }
      },
      {
        path: 'orders/:orderNo',
        name: 'order-detail',
        component: () => import('../views/OrderDetailView.vue'),
        meta: { title: '订单详情', requiresAuth: true }
      },
      {
        path: 'wallet',
        name: 'wallet',
        component: () => import('../views/WalletView.vue'),
        meta: { title: '我的钱包', requiresAuth: true }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('../views/ProfileView.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'favorites',
        name: 'favorites',
        component: () => import('../views/FavoritesView.vue'),
        meta: { title: '我的收藏', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'admin-dashboard',
        component: () => import('../views/admin/AdminDashboardView.vue'),
        meta: { title: '销售看板', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'products',
        name: 'admin-products',
        component: () => import('../views/admin/AdminProductListView.vue'),
        meta: { title: '商品管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'products/new',
        name: 'admin-product-new',
        component: () => import('../views/admin/AdminProductEditView.vue'),
        meta: { title: '新增商品', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'products/:id/edit',
        name: 'admin-product-edit',
        component: () => import('../views/admin/AdminProductEditView.vue'),
        meta: { title: '编辑商品', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'orders',
        name: 'admin-orders',
        component: () => import('../views/admin/AdminOrderListView.vue'),
        meta: { title: '订单管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'orders/:orderNo',
        name: 'admin-order-detail',
        component: () => import('../views/admin/AdminOrderDetailView.vue'),
        meta: { title: '订单详情', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('../views/ForbiddenView.vue'),
    meta: { title: '无权限' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// 首次进入或刷新时读取当前 Session 用户；受保护页面按 meta 校验。
router.beforeEach(async (to) => {
  if (!authState.loaded) {
    await loadCurrentUser()
  }
  if (to.meta.requiresAuth && !authState.user) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.requiresAdmin && authState.user?.role !== 'ADMIN') {
    return { name: 'forbidden' }
  }
  return true
})

// 统一设置浏览器标题。
router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 星槎商城` : '星槎商城'
})

export default router
