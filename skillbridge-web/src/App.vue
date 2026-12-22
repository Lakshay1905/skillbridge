<script setup lang="ts">
import Toast from 'primevue/toast'
import ConfirmDialog from 'primevue/confirmdialog'
import AppNavbar from '@/components/AppNavbar.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <Toast position="top-right" />
  <ConfirmDialog />
  <AppNavbar v-if="auth.isLoggedIn" />
  <main class="mx-auto max-w-5xl px-4 py-6">
    <RouterView />
  </main>
</template>
