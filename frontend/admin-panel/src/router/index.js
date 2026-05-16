import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  { path: '/', redirect: '/admin/login' },
  { path: '/admin/login', name: 'Login', component: () => import('../views/LoginView.vue') },
  {
    path: '/admin',
    redirect: '/admin/dashboard',
    component: () => import('../views/AdminLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/DashboardView.vue') },
      { path: 'posts', name: 'Posts', component: () => import('../views/PostsAdminView.vue') },
      { path: 'ratings', name: 'Ratings', component: () => import('../views/RatingsAdminView.vue') },
      { path: 'members', name: 'Members', component: () => import('../views/MembersAdminView.vue') },
      { path: 'members/new', name: 'NewMember', component: () => import('../views/MemberFormView.vue') },
      { path: 'members/:id/edit', name: 'EditMember', component: () => import('../views/MemberFormView.vue') },
      { path: 'validate', name: 'Validate', component: () => import('../views/ValidateView.vue') },
      { path: 'clubs', name: 'Clubs', component: () => import('../views/ClubsAdminView.vue') },
      { path: 'associations', name: 'Associations', component: () => import('../views/AssociationsAdminView.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/admin/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _, next) => {
  if (to.meta.requiresAuth) {
    const authStore = useAuthStore()
    if (!authStore.isAuthenticated) return next('/admin/login')
  }
  next()
})

export default router
