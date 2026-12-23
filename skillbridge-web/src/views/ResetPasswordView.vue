<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import AuthCard from '@/components/AuthCard.vue'
import FormField from '@/components/FormField.vue'
import { authApi } from '@/api/auth'
import { getErrorMessage } from '@/api/http'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'

const route = useRoute()
const router = useRouter()
const notify = useNotify()

const token = computed(() => (typeof route.query.token === 'string' ? route.query.token : ''))

const password = ref('')
const confirm = ref('')
const error = ref('')
const loading = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ newPassword: password, confirm })

async function submit() {
  error.value = ''
  clear()
  if (password.value.length < 6) errors.newPassword = 'Password must be at least 6 characters'
  if (confirm.value !== password.value) errors.confirm = 'The two passwords do not match'
  if (Object.keys(errors).length) return
  loading.value = true
  try {
    await authApi.resetPassword(token.value, password.value)
    notify.success('Password changed. Please log in.')
    router.push({ name: 'login' })
  } catch (e) {
    if (!fromServer(e, ['newPassword'])) error.value = getErrorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthCard title="Choose a new password">
    <template v-if="!token">
      <Message severity="error" class="mb-4">This reset link is incomplete. Please ask for a new one.</Message>
      <RouterLink to="/forgot-password" class="text-primary">Forgot password</RouterLink>
    </template>
    <form v-else @submit.prevent="submit">
      <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
      <FormField label="New password" for-id="reset-password" :error="errors.newPassword">
        <Password v-model="password" input-id="reset-password" :feedback="false" toggle-mask :invalid="!!errors.newPassword" fluid />
      </FormField>
      <FormField label="Repeat new password" for-id="reset-confirm" :error="errors.confirm">
        <Password v-model="confirm" input-id="reset-confirm" :feedback="false" toggle-mask :invalid="!!errors.confirm" fluid />
      </FormField>
      <Button type="submit" label="Change password" icon="pi pi-key" :loading="loading" fluid />
      <p class="mt-4 mb-0 text-center text-surface-600">
        <RouterLink to="/forgot-password" class="text-primary">Need a new link?</RouterLink>
      </p>
    </form>
  </AuthCard>
</template>
