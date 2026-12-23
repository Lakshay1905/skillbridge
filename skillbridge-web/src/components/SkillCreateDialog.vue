<script setup lang="ts">
import { ref } from 'vue'
import Dialog from 'primevue/dialog'
import InputText from 'primevue/inputtext'
import Button from 'primevue/button'
import FormField from '@/components/FormField.vue'
import { useSkillsStore } from '@/stores/skills'
import { useNotify } from '@/composables/useNotify'
import { useFormErrors } from '@/composables/useFormErrors'
import type { Skill } from '@/types'

const visible = defineModel<boolean>('visible', { required: true })
const emit = defineEmits<{ created: [skill: Skill] }>()

const skills = useSkillsStore()
const notify = useNotify()

const name = ref('')
const category = ref('')
const saving = ref(false)
const { errors, clear, fromServer, clearOnChange } = useFormErrors()
clearOnChange({ name, category })

async function save() {
  clear()
  if (!name.value.trim()) {
    errors.name = 'Skill name is required'
    return
  }
  saving.value = true
  try {
    const skill = await skills.createSkill(name.value, category.value)
    emit('created', skill)
    name.value = ''
    category.value = ''
    visible.value = false
  } catch (e) {
    if (!fromServer(e, ['name', 'category'])) notify.error(e)
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <Dialog v-model:visible="visible" header="Add a new skill" modal class="w-full max-w-md">
    <FormField label="Skill name" for-id="new-skill-name" :error="errors.name">
      <InputText id="new-skill-name" v-model="name" :invalid="!!errors.name" fluid />
    </FormField>
    <FormField label="Category (optional)" for-id="new-skill-category" :error="errors.category">
      <InputText id="new-skill-category" v-model="category" :invalid="!!errors.category" fluid />
    </FormField>
    <div class="flex justify-end gap-2">
      <Button label="Cancel" severity="secondary" @click="visible = false" />
      <Button label="Add skill" icon="pi pi-plus" :loading="saving" @click="save" />
    </div>
  </Dialog>
</template>
