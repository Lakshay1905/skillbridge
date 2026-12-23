<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import Card from 'primevue/card'
import DataTable from 'primevue/datatable'
import Column from 'primevue/column'
import Select from 'primevue/select'
import Button from 'primevue/button'
import SkillCreateDialog from '@/components/SkillCreateDialog.vue'
import EmptyState from '@/components/EmptyState.vue'
import FieldError from '@/components/FieldError.vue'
import { useSkillsStore } from '@/stores/skills'
import { useNotify } from '@/composables/useNotify'
import { PROFICIENCY_LEVELS, proficiencyLabel } from '@/constants'
import type { ProficiencyLevel, Skill, SkillType, UserSkill } from '@/types'

const props = defineProps<{ type: SkillType; title: string; hint: string }>()

const skills = useSkillsStore()
const notify = useNotify()

const rows = computed<UserSkill[]>(() => (props.type === 'OFFERED' ? skills.offered : skills.wanted))

const selectedSkillId = ref<number | null>(null)
const proficiency = ref<ProficiencyLevel>('INTERMEDIATE')
const adding = ref(false)
const showCreate = ref(false)
const skillError = ref('')
watch(selectedSkillId, () => (skillError.value = ''))

async function add() {
  skillError.value = ''
  if (selectedSkillId.value === null) {
    skillError.value = 'Choose a skill first'
    return
  }
  adding.value = true
  try {
    await skills.addMine(selectedSkillId.value, props.type, proficiency.value)
    selectedSkillId.value = null
    notify.success('Skill added')
  } catch (e) {
    notify.error(e)
  } finally {
    adding.value = false
  }
}

async function remove(row: UserSkill) {
  try {
    await skills.removeMine(row.id)
    notify.success('Skill removed')
  } catch (e) {
    notify.error(e)
  }
}

function onCreated(skill: Skill) {
  selectedSkillId.value = skill.id
}
</script>

<template>
  <Card>
    <template #title>{{ title }}</template>
    <template #subtitle>{{ hint }}</template>
    <template #content>
      <DataTable :value="rows" size="small" data-key="id">
        <template #empty>
          <EmptyState
            icon="pi-bookmark"
            :title="type === 'OFFERED' ? 'No skills offered yet' : 'No skills wanted yet'"
            :message="
              type === 'OFFERED'
                ? 'Add the skills you can teach. Matches are built from them.'
                : 'Add the skills you want to learn. Matches are built from them.'
            "
            compact
          />
        </template>
        <Column header="Skill">
          <template #body="{ data }">{{ data.skill.name }}</template>
        </Column>
        <Column header="Category">
          <template #body="{ data }">{{ data.skill.category ?? '-' }}</template>
        </Column>
        <Column header="Level">
          <template #body="{ data }">{{ proficiencyLabel(data.proficiency) }}</template>
        </Column>
        <Column header="">
          <template #body="{ data }">
            <Button label="Remove" icon="pi pi-trash" severity="danger" size="small" text @click="remove(data)" />
          </template>
        </Column>
      </DataTable>

      <div class="mt-4 flex flex-wrap items-center gap-2">
        <Select
          v-model="selectedSkillId"
          :options="skills.available"
          option-label="name"
          option-value="id"
          placeholder="Choose a skill"
          filter
          :invalid="!!skillError"
          class="w-64"
        />
        <Select
          v-model="proficiency"
          :options="PROFICIENCY_LEVELS"
          option-label="label"
          option-value="value"
          class="w-44"
        />
        <Button label="Add" icon="pi pi-plus" :loading="adding" @click="add" />
      </div>
      <FieldError :message="skillError" class="mt-2" />
      <p class="mt-3 mb-0 text-sm text-surface-500">
        Can't find your skill?
        <a href="#" class="text-primary" @click.prevent="showCreate = true">Add a new one</a>
      </p>
      <SkillCreateDialog v-model:visible="showCreate" @created="onCreated" />
    </template>
  </Card>
</template>
