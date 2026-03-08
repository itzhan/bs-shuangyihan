import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '../store/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('../views/home/index.vue'),
      },
      {
        path: 'activities',
        name: 'Activities',
        component: () => import('../views/activities/list.vue'),
      },
      {
        path: 'activities/:id',
        name: 'ActivityDetail',
        component: () => import('../views/activities/detail.vue'),
      },
      {
        path: 'announcements',
        name: 'Announcements',
        component: () => import('../views/announcements/list.vue'),
      },
      {
        path: 'announcements/:id',
        name: 'AnnouncementDetail',
        component: () => import('../views/announcements/detail.vue'),
      },
    ],
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/login.vue'),
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/register.vue'),
  },
  {
    path: '/user',
    component: () => import('../layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('../views/user/profile.vue'),
      },
      {
        path: 'registrations',
        name: 'MyRegistrations',
        component: () => import('../views/user/registrations.vue'),
      },
      {
        path: 'checkins',
        name: 'MyCheckins',
        component: () => import('../views/user/checkins.vue'),
      },
      {
        path: 'certificates',
        name: 'MyCertificates',
        component: () => import('../views/user/certificates.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// Route guard
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
