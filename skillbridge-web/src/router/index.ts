import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LoginView from '@/views/LoginView.vue'
import RegisterView from '@/views/RegisterView.vue'
import ForgotPasswordView from '@/views/ForgotPasswordView.vue'
import ResetPasswordView from '@/views/ResetPasswordView.vue'
import DashboardView from '@/views/DashboardView.vue'
import ProfileView from '@/views/ProfileView.vue'
import DiscoverView from '@/views/DiscoverView.vue'
import RequestsView from '@/views/RequestsView.vue'
import ExchangesView from '@/views/ExchangesView.vue'
import ExchangeDetailView from '@/views/ExchangeDetailView.vue'
import PublicProfileView from '@/views/PublicProfileView.vue'
import QuestionsView from '@/views/QuestionsView.vue'
import QuestionDetailView from '@/views/QuestionDetailView.vue'

declare module 'vue-router' {
  interface RouteMeta {
    requiresAuth?: boolean
    guestOnly?: boolean
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginView, meta: { guestOnly: true } },
    { path: '/register', name: 'register', component: RegisterView, meta: { guestOnly: true } },
    { path: '/forgot-password', name: 'forgot-password', component: ForgotPasswordView, meta: { guestOnly: true } },
    { path: '/reset-password', name: 'reset-password', component: ResetPasswordView },
    { path: '/', name: 'dashboard', component: DashboardView, meta: { requiresAuth: true } },
    { path: '/profile', name: 'profile', component: ProfileView, meta: { requiresAuth: true } },
    { path: '/discover', name: 'discover', component: DiscoverView, meta: { requiresAuth: true } },
    { path: '/requests', name: 'requests', component: RequestsView, meta: { requiresAuth: true } },
    { path: '/exchanges', name: 'exchanges', component: ExchangesView, meta: { requiresAuth: true } },
    { path: '/exchanges/:id', name: 'exchange-detail', component: ExchangeDetailView, meta: { requiresAuth: true } },
    { path: '/questions', name: 'questions', component: QuestionsView, meta: { requiresAuth: true } },
    { path: '/questions/:id', name: 'question-detail', component: QuestionDetailView, meta: { requiresAuth: true } },
    { path: '/users/:id', name: 'user-profile', component: PublicProfileView, meta: { requiresAuth: true } },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
  scrollBehavior(to) {
    if (to.hash) return { el: to.hash, top: 80 }
    return { top: 0 }
  },
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.loadUser()

  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && auth.isLoggedIn) {
    return { name: 'dashboard' }
  }
})

export default router
