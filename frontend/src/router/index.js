import { createRouter, createWebHistory } from 'vue-router'

/**
 * 路由配置
 * 管理员和供应商共用前端，通过菜单权限控制显示
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: () => {
      const menusStr = sessionStorage.getItem('menus')
      if (menusStr) {
        const menus = JSON.parse(menusStr)
        if (menus.length > 0) {
          const first = menus[0]
          if (first.children && first.children.length > 0) return first.children[0].path || '/dashboard'
          if (first.path) return first.path
        }
      }
      return '/dashboard'
    },
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页概览' } },
      { path: 'user/list', name: 'UserList', component: () => import('../views/user/UserList.vue'), meta: { title: '用户列表' } },
      { path: 'system/role', name: 'RoleList', component: () => import('../views/role/RoleList.vue'), meta: { title: '角色管理' } },
      { path: 'goods/list', name: 'GoodsList', component: () => import('../views/goods/GoodsList.vue'), meta: { title: '商品列表' } },
      { path: 'goods/audit', name: 'GoodsAudit', component: () => import('../views/goods/GoodsAudit.vue'), meta: { title: '商品审核' } },
      { path: 'goods/category', name: 'CategoryList', component: () => import('../views/goods/CategoryList.vue'), meta: { title: '分类管理' } },
      { path: 'order/list', name: 'OrderList', component: () => import('../views/order/OrderList.vue'), meta: { title: '订单列表' } },
      { path: 'order/group', name: 'GroupList', component: () => import('../views/order/GroupList.vue'), meta: { title: '拼团管理' } },
      { path: 'order/aftersale', name: 'AfterSaleList', component: () => import('../views/order/AfterSaleList.vue'), meta: { title: '售后管理' } },
      { path: 'leader/list', name: 'LeaderList', component: () => import('../views/leader/LeaderList.vue'), meta: { title: '团长列表' } },
      { path: 'leader/audit', name: 'LeaderAudit', component: () => import('../views/leader/LeaderAudit.vue'), meta: { title: '团长审核' } },
      { path: 'supplier/list', name: 'SupplierList', component: () => import('../views/supplier/SupplierList.vue'), meta: { title: '供应商列表' } },
      { path: 'supplier/audit', name: 'SupplierAudit', component: () => import('../views/supplier/SupplierAudit.vue'), meta: { title: '供应商审核' } },
      { path: 'ad/list', name: 'AdvertisementList', component: () => import('../views/content/AdvertisementList.vue'), meta: { title: '广告列表' } },
      { path: 'notice/list', name: 'NoticeList', component: () => import('../views/content/NoticeList.vue'), meta: { title: '公告列表' } },
      { path: 'supplier/goods', name: 'MyGoods', component: () => import('../views/supplier/MyGoods.vue'), meta: { title: '我的商品' } },
      { path: 'supplier/order', name: 'MyOrder', component: () => import('../views/supplier/MyOrder.vue'), meta: { title: '我的订单' } },
      { path: 'supplier/sales', name: 'SalesData', component: () => import('../views/supplier/SalesData.vue'), meta: { title: '销售数据' } },
      { path: 'profile', name: 'Profile', component: () => import('../views/Profile.vue'), meta: { title: '个人信息' } },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const user = sessionStorage.getItem('user')
  if (to.path !== '/login' && !user) {
    next('/login')
  } else {
    next()
  }
})

export default router
