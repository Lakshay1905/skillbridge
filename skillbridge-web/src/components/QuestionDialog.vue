<script setup lang="ts">
import { ref, watch } from 'vue'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Textarea from 'primevue/textarea'
import Select from 'primevue/select'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useQuestionsStore } from '@/stores/questions'
import { useSkillsStore } from '@/stores/skills'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import type { QuestionDetail } from '@/types'

const props = defineProps<{ question: QuestionDetail | null }>()
const emit = defineEmits<{ saved: [id: number] }>()
const visible = defineModel<boolean>('visible', { required: true })

const store = useQuestionsStore()
const skills = useSkillsStore()
const notify = useNotify()

const skillId = ref<number | null>(null)
const title = ref('')
const body = ref('')
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ skillId, title, body })

watch(visible, async (open) => {
  if (!open) return
  clear()
  skillId.value = props.question?.skill.id ?? null
  title.value = props.question?.title ?? ''
  body.value = props.question?.body ?? ''
  try {
    if (skills.catalog.length === 0) await skills.loadCatalog()
  } catch (e) {
    notify.error(e)
  }
})

async function save() {
  clear()
  if (skillId.value === null) errors.skillId = 'Please choose a skill'
  if (!title.value.trim()) errors.title = 'Title is required'
  if (!body.value.trim()) errors.body = 'Please describe your question'
  if (Object.keys(errors).length) return
  const payload = { skillId: skillId.value, title: title.value, body: body.value }
  saving.value = true
  try {
    let id: number
    if (props.question) {
      await store.update(payload)
      id = props.question.id
    } else {
      id = await store.create(payload)
    }
    notify.success(props.question ? 'Question updated' : 'Question posted')
    visible.value = false
    emit('saved', id)
  } catch (e) {
    if (!fromServer(e, ['skillId', 'title', 'body'])) notify.error(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" :header="question ? 'Edit question' : 'Ask a question'" modal class="w-full max-w-lg">
    <FormField label="Skill" for-id="question-skill" :error="errors.skillId">
      <Select
        v-model="skillId"
        input-id="question-skill"
        :options="skills.catalog"
        option-label="name"
        option-value="id"
        placeholder="What is your question about?"
        filter
        :invalid="!!errors.skillId"
        fluid
      />
    </FormField>
    <FormField label="Title" for-id="question-title" :error="errors.title">
      <InputText id="question-title" v-model="title" placeholder="One short sentence" :invalid="!!errors.title" fluid />
    </FormField>
    <FormField label="Details" for-id="question-body" :error="errors.body">
      <Textarea id="question-body" v-model="body" rows="5" :invalid="!!errors.body" fluid />
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button :label="question ? 'Save' : 'Post question'" :loading="saving" @click="save" />
    </div>
  </Dialog>
</template>
