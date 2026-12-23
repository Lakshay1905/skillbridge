import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { skillsApi } from '@/api/skills'
import type { ProficiencyLevel, Skill, SkillType, UserSkill } from '@/types'

export const useSkillsStore = defineStore('skills', () => {
  const catalog = ref<Skill[]>([])
  const mine = ref<UserSkill[]>([])

  const offered = computed(() => mine.value.filter((s) => s.type === 'OFFERED'))
  const wanted = computed(() => mine.value.filter((s) => s.type === 'WANTED'))
  const available = computed(() => {
    const used = new Set(mine.value.map((s) => s.skill.id))
    return catalog.value.filter((s) => !used.has(s.id))
  })

  async function loadCatalog() {
    catalog.value = await skillsApi.list()
  }

  async function loadMine() {
    mine.value = await skillsApi.listMine()
  }

  async function createSkill(name: string, category: string): Promise<Skill> {
    const skill = await skillsApi.create({ name, category })
    if (!catalog.value.some((s) => s.id === skill.id)) {
      catalog.value = [...catalog.value, skill].sort((a, b) => a.name.localeCompare(b.name))
    }
    return skill
  }

  async function addMine(skillId: number, type: SkillType, proficiency: ProficiencyLevel) {
    const created = await skillsApi.addMine({ skillId, type, proficiency })
    mine.value = [...mine.value, created]
  }

  async function removeMine(id: number) {
    await skillsApi.removeMine(id)
    mine.value = mine.value.filter((s) => s.id !== id)
  }

  return { catalog, mine, offered, wanted, available, loadCatalog, loadMine, createSkill, addMine, removeMine }
})
