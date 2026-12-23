<script setup lang="ts">
import { ref } from 'vue'
import Card from 'primevue/card'
import Password from 'primevue/password'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { usersApi } from '@/api/users'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import { isAxiosError } from 'axios'
import { getErrorMessage } from '@/api/http'

const notify = useNotify()

const current = ref('')
const next = ref('')
const confirm = ref('')
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ currentPassword: current, newPassword: next, confirm })

async function save() {
  clear()
  if (!current.value) errors.currentPassword = 'Please enter your current password'
  if (next.value.length < 6) errors.newPassword = 'New password must be at least 6 characters'
  if (confirm.value !== next.value) errors.confirm = 'The two new passwords do not match'
  if (Object.keys(errors).length) return
  saving.value = true
  try {
    await usersApi.changePassword(current.value, next.value)
    current.value = next.value = confirm.value = ''
    notify.success('Password changed')
  } catch (e) {
    if (fromServer(e, ['currentPassword', 'newPassword'])) return
    if (isAxiosError(e) && e.response?.status === 400) {
      errors[getErrorMessage(e).startsWith('Current') ? 'currentPassword' : 'newPassword'] = getErrorMessage(e)
    } else {
      notify.error(e)
    }
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Card id="change-password">
    <template #title>Change password</template>
    <template #content>
      <form @submit.prevent="save">
        <FormField label="Current password" for-id="cp-current" :error="errors.currentPassword">
          <Password v-model="current" input-id="cp-current" :feedback="false" toggle-mask :invalid="!!errors.currentPassword" fluid />
        </FormField>
        <FormField label="New password" for-id="cp-new" :error="errors.newPassword">
          <Password v-model="next" input-id="cp-new" :feedback="false" toggle-mask :invalid="!!errors.newPassword" fluid />
        </FormField>
        <FormField label="Repeat new password" for-id="cp-confirm" :error="errors.confirm">
          <Password v-model="confirm" input-id="cp-confirm" :feedback="false" toggle-mask :invalid="!!errors.confirm" fluid />
        </FormField>
        <Button type="submit" label="Change password" icon="pi pi-key" :loading="saving" />
      </form>
    </template>
  </Card>
</template>
