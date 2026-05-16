import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/HomeView.vue') },
  { path: '/posts', name: 'Posts', component: () => import('../views/PostsView.vue') },
  { path: '/posts/:id', name: 'PostDetail', component: () => import('../views/PostDetailView.vue') },
  { path: '/ratings', name: 'Ratings', component: () => import('../views/RatingsView.vue') },
  { path: '/affiliates', name: 'Affiliates', component: () => import('../views/AffiliatesView.vue') },
  { path: '/affiliates/:id', name: 'AffiliateDetail', component: () => import('../views/AffiliateDetailView.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
