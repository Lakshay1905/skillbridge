<script setup lang="ts">
import Card from 'primevue/card'
import PageTitle from '@/components/PageTitle.vue'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
</script>

<template>
  <PageTitle title="Dashboard" :subtitle="`Welcome, ${auth.user?.name ?? ''}`" />
  <Card>
    <template #content>
      <p class="m-0">You are logged in.</p>
    </template>
  </Card>
</template>
