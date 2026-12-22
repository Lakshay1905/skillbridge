<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import InputText from 'primevue/inputtext'
import Password from 'primevue/password'
import Button from 'primevue/button'
import Message from 'primevue/message'
import AuthCard from '@/components/AuthCard.vue'
import FormField from '@/components/FormField.vue'
import { useAuthStore } from '@/stores/auth'
import { getErrorMessage } from '@/api/http'
import { isAxiosError } from 'axios'
import { useFormErrors } from '@/composables/useFormErrors'

const auth = useAuthStore()
const router = useRouter()

const name = ref('')
const email = ref('')
const password = ref('')
const confirm = ref('')
const error = ref('')
const loading = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ name, email, password, confirm })

async function submit() {
  error.value = ''
  clear()
  if (!name.value.trim()) errors.name = 'Please enter your name'
  if (!email.value.trim()) errors.email = 'Please enter your email'
  if (!password.value) errors.password = 'Please choose a password'
  else if (password.value.length < 6) errors.password = 'Password must be at least 6 characters'
  if (password.value && confirm.value !== password.value) errors.confirm = 'The two passwords do not match'
  if (Object.keys(errors).length) return
  loading.value = true
  try {
    await auth.register(name.value, email.value, password.value)
    router.push('/')
  } catch (e) {
    if (isAxiosError(e) && e.response?.status === 409) errors.email = getErrorMessage(e) // email already registered
    else if (!fromServer(e, ['name', 'email', 'password'])) error.value = getErrorMessage(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <AuthCard title="Create your account">
    <form @submit.prevent="submit">
      <Message v-if="error" severity="error" class="mb-4">{{ error }}</Message>
      <FormField label="Name" for-id="name" :error="errors.name">
        <InputText id="name" v-model="name" autocomplete="name" :invalid="!!errors.name" fluid />
      </FormField>
      <FormField label="Email" for-id="email" :error="errors.email">
        <InputText id="email" v-model="email" type="email" autocomplete="email" :invalid="!!errors.email" fluid />
      </FormField>
      <FormField label="Password" for-id="password" :error="errors.password">
        <Password v-model="password" input-id="password" :feedback="false" toggle-mask :invalid="!!errors.password" fluid />
      </FormField>
      <FormField label="Confirm password" for-id="confirm" :error="errors.confirm">
        <Password v-model="confirm" input-id="confirm" :feedback="false" toggle-mask :invalid="!!errors.confirm" fluid />
      </FormField>
      <Button type="submit" label="Register" icon="pi pi-user-plus" :loading="loading" fluid />
    </form>
    <p class="mt-4 mb-0 text-center text-surface-600">
      Already have an account?
      <RouterLink to="/login" class="text-primary">Log in</RouterLink>
    </p>
  </AuthCard>
</template>
