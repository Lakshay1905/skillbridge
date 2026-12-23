<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import AuthCard from '@/components/AuthCard.vue'
import FormField from '@/components/FormField.vue'
import { useAuthStore } from '@/stores/auth'
import { getErrorMessage } from '@/api/http'
import { useFormErrors } from '@/composables/useFormErrors'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const email = ref('')
const password = ref('')
const error = ref('')
const loading = ref(false)
const { errors, clear, clearOnChange } = useFormErrors()
clearOnChange({ email, password })

async function submit() {
  error.value = ''
  clear()
  if (!email.value.trim()) errors.email = 'Please enter your email'
  if (!password.value) errors.password = 'Please enter your password'
  if (Object.keys(errors).length) return
  loading.value = true
  try {
    await auth.login(email.value, password.value)
    const redirect = route.query.redirect
    router.push(typeof redirect === 'string' ? redirect : '/')
  } catch (e) {
    error.value = getErrorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthCard title="Log in">
    <form @submit.prevent="submit">
      <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
      <FormField label="Email" for-id="email" :error="errors.email">
        <InputText id="email" v-model="email" type="email" autocomplete="email" :invalid="!!errors.email" fluid />
      </FormField>
      <FormField label="Password" for-id="password" :error="errors.password">
        <Password v-model="password" input-id="password" :feedback="false" toggle-mask :invalid="!!errors.password" fluid />
      </FormField>
      <p class="mt-0 mb-4 text-right text-sm">
        <RouterLink to="/forgot-password" class="text-primary">Forgot password?</RouterLink>
      </p>
      <Button type="submit" label="Log in" icon="pi pi-sign-in" :loading="loading" fluid />
    </form>
    <p class="mt-4 mb-0 text-center text-surface-600">
      New here?
      <RouterLink to="/register" class="text-primary">Create an account</RouterLink>
    </p>
  </AuthCard>
</template>
