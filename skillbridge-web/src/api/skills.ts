import { http } from './http'
import type { ProficiencyLevel, Skill, SkillType, UserSkill } from '@/types'

export const skillsApi = {
  list: () => http.get<Skill[]>('/skills').then((r) => r.data),

  create: (data: { name: string; category?: string }) =>
    http.post<Skill>('/skills', data).then((r) => r.data),

  listMine: () => http.get<UserSkill[]>('/users/me/skills').then((r) => r.data),

  addMine: (data: { skillId: number; type: SkillType; proficiency: ProficiencyLevel }) =>
    http.post<UserSkill>('/users/me/skills', data).then((r) => r.data),

  removeMine: (id: number) => http.delete(`/users/me/skills/${id}`),
}
