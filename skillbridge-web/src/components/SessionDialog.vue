<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import InputNumber from 'primevue/inputnumber'
import Textarea from 'primevue/textarea'
import DatePicker from 'primevue/datepicker'
import Select from 'primevue/select'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useExchangesStore } from '@/stores/exchanges'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import { toLocalDateTime } from '@/utils/format'
import type { SessionItem } from '@/types'

const props = defineProps<{ session: SessionItem | null }>()
const visible = defineModel<boolean>('visible', { required: true })

const store = useExchangesStore()
const notify = useNotify()

const topic = ref('')
const description = ref('')
const scheduledAt = ref<Date | null>(null)
const duration = ref<number>(60)
const meetingLink = ref('')
const skillId = ref<number | null>(null)

const skillOptions = computed(() => {
  const e = store.current
  if (!e) return []
  return [
    { id: e.iTeach.id, label: `${e.iTeach.name} (taught by you)` },
    { id: e.iLearn.id, label: `${e.iLearn.name} (taught by ${e.partner.name})` },
  ]
})
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ topic, scheduledAt, durationMinutes: duration, meetingLink, skillId, description })

watch(visible, (open) => {
  if (!open) return
  clear()
  topic.value = props.session?.topic ?? ''
  description.value = props.session?.description ?? ''
  scheduledAt.value = props.session ? new Date(props.session.scheduledAt) : null
  duration.value = props.session?.durationMinutes ?? 60
  meetingLink.value = props.session?.meetingLink ?? ''
  skillId.value = props.session?.skill?.id ?? null
})

function openMeet() {
  window.open('https://meet.new', '_blank', 'noopener')
}

function validate(): boolean {
  clear()
  if (!topic.value.trim()) errors.topic = 'Topic is required'
  if (!scheduledAt.value) errors.scheduledAt = 'Choose a date and time'
  if (!duration.value || duration.value < 15 || duration.value > 480) errors.durationMinutes = 'Duration must be 15 to 480 minutes'
  const link = meetingLink.value.trim()
  if (link && !/^https?:\/\/\S+$/.test(link)) errors.meetingLink = 'Meeting link must start with http:// or https://'
  return Object.keys(errors).length === 0
}

async function save() {
  if (!validate()) return
  const payload = {
    topic: topic.value,
    description: description.value,
    scheduledAt: toLocalDateTime(scheduledAt.value!),
    durationMinutes: duration.value,
    meetingLink: meetingLink.value.trim(),
    skillId: skillId.value,
  }
  saving.value = true
  try {
    if (props.session) await store.updateSession(props.session.id, payload)
    else await store.addSession(payload)
    notify.success(props.session ? 'Session updated' : 'Session scheduled')
    visible.value = false
  } catch (e) {
    if (!fromServer(e, ['topic', 'description', 'scheduledAt', 'durationMinutes', 'meetingLink', 'skillId'])) notify.error(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" :header="session ? 'Edit session' : 'Schedule a session'" modal class="w-full max-w-lg">
    <FormField label="Topic" for-id="session-topic" :error="errors.topic">
      <InputText id="session-topic" v-model="topic" :invalid="!!errors.topic" fluid />
    </FormField>
    <FormField label="Skill taught (optional)" for-id="session-skill" :error="errors.skillId">
      <Select
        v-model="skillId"
        input-id="session-skill"
        :options="skillOptions"
        option-label="label"
        option-value="id"
        placeholder="Which skill is taught in this session?"
        show-clear
        fluid
      />
    </FormField>
    <FormField label="Details (optional)" for-id="session-description" :error="errors.description">
      <Textarea id="session-description" v-model="description" rows="2" :invalid="!!errors.description" fluid />
    </FormField>
    <FormField label="Date and time" for-id="session-when" :error="errors.scheduledAt">
      <DatePicker
        v-model="scheduledAt"
        input-id="session-when"
        show-time
        hour-format="24"
        date-format="dd/mm/yy"
        :invalid="!!errors.scheduledAt"
        fluid
      />
    </FormField>
    <FormField label="Duration (minutes)" for-id="session-duration" :error="errors.durationMinutes">
      <InputNumber v-model="duration" input-id="session-duration" :min="15" :max="480" :step="15" :invalid="!!errors.durationMinutes" fluid />
    </FormField>
    <FormField label="Meeting link (optional)" for-id="session-link" :error="errors.meetingLink">
      <div class="flex gap-2">
        <InputText id="session-link" v-model="meetingLink" placeholder="https://meet.google.com/..." :invalid="!!errors.meetingLink" fluid />
        <Button label="Create Meet" icon="pi pi-video" severity="secondary" class="shrink-0" @click="openMeet" />
      </div>
      <small class="text-surface-500">Click "Create Meet", copy the link from the new tab and paste it here.</small>
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button label="Save" icon="pi pi-save" :loading="saving" @click="save" />
    </div>
  </Dialog>
</template>
