<script setup lang="ts">
import { ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import DatePicker from 'primevue/datepicker'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useExchangesStore } from '@/stores/exchanges'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import { toLocalDate } from '@/utils/format'
import type { Goal } from '@/types'

const props = defineProps<{ goal: Goal | null }>()
const visible = defineModel<boolean>('visible', { required: true })

const store = useExchangesStore()
const notify = useNotify()

const title = ref('')
const description = ref('')
const targetDate = ref<Date | null>(null)
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ title, description, targetDate })

watch(visible, (open) => {
  if (!open) return
  clear()
  title.value = props.goal?.title ?? ''
  description.value = props.goal?.description ?? ''
  targetDate.value = props.goal?.targetDate ? new Date(props.goal.targetDate + 'T00:00:00') : null
})

async function save() {
  clear()
  if (!title.value.trim()) {
    errors.title = 'Goal title is required'
    return
  }
  const payload = {
    title: title.value,
    description: description.value,
    targetDate: targetDate.value ? toLocalDate(targetDate.value) : null,
    status: props.goal ? (props.goal.status as 'PENDING' | 'DONE') : undefined,
  }
  saving.value = true
  try {
    if (props.goal) await store.updateGoal(props.goal.id, payload)
    else await store.addGoal(payload)
    notify.success(props.goal ? 'Goal updated' : 'Goal added')
    visible.value = false
  } catch (e) {
    if (!fromServer(e, ['title', 'description', 'targetDate'])) notify.error(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" :header="goal ? 'Edit goal' : 'Add a learning goal'" modal class="w-full max-w-lg">
    <FormField label="Goal" for-id="goal-title" :error="errors.title">
      <InputText id="goal-title" v-model="title" :invalid="!!errors.title" fluid />
    </FormField>
    <FormField label="Details (optional)" for-id="goal-description" :error="errors.description">
      <Textarea id="goal-description" v-model="description" rows="3" :invalid="!!errors.description" fluid />
    </FormField>
    <FormField label="Target date (optional)" for-id="goal-date" :error="errors.targetDate">
      <DatePicker v-model="targetDate" input-id="goal-date" date-format="dd/mm/yy" show-button-bar :invalid="!!errors.targetDate" fluid />
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button label="Save" icon="pi pi-save" :loading="saving" @click="save" />
    </div>
  </Dialog>
</template>
