import Vue from 'vue'
import VueRouter from 'vue-router'
import { Message } from 'element-ui'
import { getToken } from '@/utils/auth'

import Layout from '@/views/Layout.vue'

Vue.use(VueRouter)

var routes = [
  {
    path: '/',
    name: 'home',
    component: Layout
  },
  {
    path: '/orders',
    name: 'orders',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/manage-orders',
    name: 'manage-orders',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/cart',
    name: 'cart',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/admin-view-shops',
    name: 'admin-view-shops',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/manage-shops',
    name: 'manage-shops',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/manage-goods',
    name: 'manage-goods',
    component: Layout,
    meta: { requiresAuth: true }
  },
  {
    path: '/manage-users',
    name: 'manage-users',
    component: Layout,
    meta: { requiresAuth: true }
  }
]

var router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes: routes
})

router.beforeEach(function (to, from, next) {
  if (to && to.meta && to.meta.requiresAuth) {
    var token = getToken()
    if (!token) {
      Message.warning('请先登录')
      next('/')
      return
    }
  }
  next()
})




export default router

