<script setup lang="ts">
import { ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import Rating from 'primevue/rating'
import Textarea from 'primevue/textarea'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useExchangesStore } from '@/stores/exchanges'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'

defineProps<{ partnerName: string }>()
const visible = defineModel<boolean>('visible', { required: true })

const store = useExchangesStore()
const notify = useNotify()

const rating = ref<number | undefined>(undefined)
const feedback = ref('')
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ rating, feedback })

watch(visible, (open) => {
  if (!open) return
  clear()
  rating.value = undefined
  feedback.value = ''
})

async function save() {
  clear()
  if (!rating.value) {
    errors.rating = 'Please choose a rating from 1 to 5 stars'
    return
  }
  saving.value = true
  try {
    await store.addReview({ rating: rating.value, feedback: feedback.value })
    notify.success('Review submitted')
    visible.value = false
  } catch (e) {
    if (!fromServer(e, ['rating', 'feedback'])) notify.error(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" :header="`Review ${partnerName}`" modal class="w-full max-w-lg">
    <FormField label="Rating" for-id="review-rating" :error="errors.rating">
      <Rating v-model="rating" input-id="review-rating" :cancel="false" />
    </FormField>
    <FormField label="Feedback (optional)" for-id="review-feedback" :error="errors.feedback">
      <Textarea id="review-feedback" v-model="feedback" rows="4" :invalid="!!errors.feedback" fluid />
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button label="Submit review" icon="pi pi-star" :loading="saving" @click="save" />
    </div>
  </Dialog>
</template>
