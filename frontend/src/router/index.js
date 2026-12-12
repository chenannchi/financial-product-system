import { createRouter, createWebHistory } from 'vue-router'
import { getUser } from '../stores/user'
import LoginView from '../views/LoginView.vue'
import FavoriteListView from '../views/FavoriteListView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/favorites' },
    { path: '/login', component: LoginView },
    { path: '/favorites', component: FavoriteListView, meta: { requiresAuth: true } },
  ],
})

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !getUser()) return '/login'
  if (to.path === '/login' && getUser()) return '/favorites'
})

export default router
