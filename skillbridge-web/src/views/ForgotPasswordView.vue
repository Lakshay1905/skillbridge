<script setup lang="ts">
import { ref } from 'vue'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import Message from 'primevue/message'
import AuthCard from '@/components/AuthCard.vue'
import FormField from '@/components/FormField.vue'
import { authApi } from '@/api/auth'
import { getErrorMessage } from '@/api/http'
import { useFormErrors } from '@/composables/useFormErrors'
import type { MessageResponse } from '@/types'

const email = ref('')
const error = ref('')
const loading = ref(false)
const result = ref<MessageResponse | null>(null)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ email })

async function submit() {
  error.value = ''
  clear()
  if (!email.value.trim()) {
    errors.email = 'Please enter your email'
    return
  }
  loading.value = true
  try {
    result.value = await authApi.forgotPassword(email.value)
  } catch (e) {
    if (!fromServer(e, ['email'])) error.value = getErrorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthCard title="Forgot password">
    <template v-if="result">
      <Message severity="success" class="mb-4">{{ result.message }}</Message>
      <p v-if="result.resetPath" class="mt-0 mb-4">
        Demo mode: <RouterLink :to="result.resetPath" class="text-primary">open the reset link</RouterLink>
      </p>
      <p v-else class="mt-0 mb-4 text-sm text-surface-500">
        This project has no mail server, so the link is written to the backend console instead of being emailed.
      </p>
    </template>
    <form v-else @submit.prevent="submit">
      <p class="mt-0 mb-4 text-surface-600">Enter your email and we will create a link to choose a new password.</p>
      <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
      <FormField label="Email" for-id="forgot-email" :error="errors.email">
        <InputText id="forgot-email" v-model="email" type="email" autocomplete="email" :invalid="!!errors.email" fluid />
      </FormField>
      <Button type="submit" label="Create reset link" icon="pi pi-link" :loading="loading" fluid />
    </form>
    <p class="mt-4 mb-0 text-center text-surface-600">
      <RouterLink to="/login" class="text-primary">Back to log in</RouterLink>
    </p>
  </AuthCard>
</template>
