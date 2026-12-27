<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Badge from 'primevue/badge'
import Button from 'primevue/button'
import Menu from 'primevue/menu'
import UserAvatar from '@/components/UserAvatar.vue'
import { useAuthStore } from '@/stores/auth'
import { useRequestsStore } from '@/stores/requests'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const requests = useRequestsStore()

const menuOpen = ref(false)

const pending = computed(() => requests.pendingCount)
watch(
  () => route.fullPath,
  async () => {
    menuOpen.value = false
    try {
      await requests.loadInbox()
    } catch {
    }
  },
  { immediate: true },
)

const links = [
  { label: 'Dashboard', to: '/', icon: 'pi-home' },
  { label: 'Discover', to: '/discover', icon: 'pi-search' },
  { label: 'Requests', to: '/requests', icon: 'pi-inbox' },
  { label: 'My Exchanges', to: '/exchanges', icon: 'pi-arrow-right-arrow-left' },
  { label: 'Q&A', to: '/questions', icon: 'pi-comments' },
]

function logout() {
  auth.logout()
  router.push({ name: 'login' })
}

const userMenu = ref()
const userMenuItems = [
  { label: 'My Profile', icon: 'pi pi-user', command: () => router.push('/profile') },
  { label: 'Change password', icon: 'pi pi-key', command: () => router.push({ path: '/profile', hash: '#change-password' }) },
  { separator: true },
  { label: 'Logout', icon: 'pi pi-sign-out', command: logout },
]
</script>

<template>
  <header class="sticky top-0 z-40 border-b border-surface-200 bg-surface-0 shadow-sm">
    <nav class="mx-auto max-w-5xl px-4 py-3">
      <div class="flex items-center gap-4">
        <RouterLink to="/" class="text-xl font-bold text-primary no-underline hover:no-underline">SkillBridge</RouterLink>

        <div class="hidden items-center gap-1 lg:flex">
          <RouterLink
            v-for="link in links"
            :key="link.to"
            :to="link.to"
            class="flex items-center gap-2 rounded-md px-3 py-2 text-surface-600 no-underline hover:bg-surface-100 hover:text-primary hover:no-underline"
            active-class="font-semibold text-primary"
          >
            <i :class="['pi', link.icon]" />
            {{ link.label }}
            <Badge v-if="link.to === '/requests' && pending > 0" :value="pending" severity="danger" />
          </RouterLink>
        </div>

        <div class="ml-auto flex items-center gap-3">
          <button
            v-if="auth.user"
            type="button"
            class="flex cursor-pointer items-center gap-2 rounded-full border-0 bg-transparent p-1 pr-2 text-surface-600 hover:bg-surface-100"
            aria-haspopup="true"
            aria-controls="user-menu"
            aria-label="Account menu"
            @click="userMenu.toggle($event)"
          >
            <UserAvatar :name="auth.user.name" />
            <span class="hidden sm:inline">{{ auth.user.name }}</span>
            <i class="pi pi-chevron-down text-xs" />
          </button>
          <Menu id="user-menu" ref="userMenu" :model="userMenuItems" popup />

          <span class="lg:hidden">
            <Button
              :label="menuOpen ? 'Close' : 'Menu'"
              :icon="menuOpen ? 'pi pi-times' : 'pi pi-bars'"
              severity="secondary"
              size="small"
              :aria-expanded="menuOpen"
              @click="menuOpen = !menuOpen"
            />
            <Badge v-if="pending > 0 && !menuOpen" :value="pending" severity="danger" class="ml-1" />
          </span>
        </div>
      </div>

      <div v-if="menuOpen" class="mt-3 flex flex-col gap-1 border-t border-surface-200 pt-3 lg:hidden">
        <RouterLink
          v-for="link in links"
          :key="link.to"
          :to="link.to"
          class="flex items-center gap-3 rounded px-2 py-2 text-surface-600 hover:bg-surface-100"
          active-class="font-semibold text-primary"
        >
          <i :class="['pi', link.icon]" />
          {{ link.label }}
          <Badge v-if="link.to === '/requests' && pending > 0" :value="pending" severity="danger" />
        </RouterLink>
      </div>
    </nav>
  </header>
</template>
