<script setup lang="ts">
import { ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import Select from 'primevue/select'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useRequestsStore } from '@/stores/requests'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import type { Match } from '@/types'

const props = defineProps<{ match: Match | null }>()
const visible = defineModel<boolean>('visible', { required: true })
const emit = defineEmits<{ sent: [] }>()

const requests = useRequestsStore()
const notify = useNotify()

const offeredSkillId = ref<number | null>(null)
const wantedSkillId = ref<number | null>(null)
const message = ref('')
const sending = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ offeredSkillId, wantedSkillId, message })

watch(visible, (open) => {
  if (open && props.match) {
    clear()
    offeredSkillId.value = props.match.iCanTeachThem[0]?.id ?? null
    wantedSkillId.value = props.match.theyCanTeachMe[0]?.id ?? null
    message.value = ''
  }
})

async function send() {
  clear()
  if (offeredSkillId.value === null) errors.offeredSkillId = 'Choose the skill you will teach'
  if (wantedSkillId.value === null) errors.wantedSkillId = 'Choose the skill you want to learn'
  if (!props.match || offeredSkillId.value === null || wantedSkillId.value === null) return
  sending.value = true
  try {
    await requests.send(props.match.userId, offeredSkillId.value, wantedSkillId.value, message.value)
    notify.success('Request sent')
    visible.value = false
    emit('sent')
  } catch (e) {
    if (!fromServer(e, ['offeredSkillId', 'wantedSkillId', 'message'])) notify.error(e)
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" :header="`Request an exchange with ${match?.name ?? ''}`" modal class="w-full max-w-lg">
    <FormField label="I will teach" for-id="req-offered" :error="errors.offeredSkillId">
      <Select
        v-model="offeredSkillId"
        input-id="req-offered"
        :options="match?.iCanTeachThem ?? []"
        option-label="name"
        option-value="id"
        :invalid="!!errors.offeredSkillId"
        fluid
      />
    </FormField>
    <FormField label="I want to learn" for-id="req-wanted" :error="errors.wantedSkillId">
      <Select
        v-model="wantedSkillId"
        input-id="req-wanted"
        :options="match?.theyCanTeachMe ?? []"
        option-label="name"
        option-value="id"
        :invalid="!!errors.wantedSkillId"
        fluid
      />
    </FormField>
    <FormField label="Message (optional)" for-id="req-message" :error="errors.message">
      <Textarea id="req-message" v-model="message" rows="3" :invalid="!!errors.message" fluid />
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button label="Send request" icon="pi pi-send" :loading="sending" @click="send" />
    </div>
  </Dialog>
</template>
