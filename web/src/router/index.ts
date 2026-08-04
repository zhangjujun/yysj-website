import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/HomeView.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/works',
    name: 'Works',
    component: () => import('@/views/WorksView.vue'),
    meta: { title: '优秀作品' }
  },
  {
    path: '/partners',
    name: 'Partners',
    component: () => import('@/views/PartnersView.vue'),
    meta: { title: '合作伙伴' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/AboutView.vue'),
    meta: { title: '公司介绍' }
  },
  {
    path: '/works/:id',
    name: 'WorkDetail',
    component: () => import('@/views/WorkDetailView.vue'),
    meta: { title: '作品详情' }
  },
  {
    path: '/contact-us',
    name: 'ContactUs',
    component: () => import('@/views/contact-us/ContactUs.vue'),
    meta: { title: '联系我们' }
  },
  {
    path: '/cms/team-member',
    name: 'CmsTeamMember',
    component: () => import('@/views/cms/team-member/TeamMemberList.vue'),
    meta: { title: '团队成员管理', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  if (to.meta.title) {
    document.title = `${to.meta.title} - 印象品牌`
  }
  next()
})

export default router
