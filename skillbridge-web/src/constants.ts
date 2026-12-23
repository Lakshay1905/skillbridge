import type { ProficiencyLevel } from '@/types'

export const PROFICIENCY_LEVELS: { label: string; value: ProficiencyLevel }[] = [
  { label: 'Beginner', value: 'BEGINNER' },
  { label: 'Intermediate', value: 'INTERMEDIATE' },
  { label: 'Advanced', value: 'ADVANCED' },
  { label: 'Expert', value: 'EXPERT' },
]

export function proficiencyLabel(value: ProficiencyLevel): string {
  return PROFICIENCY_LEVELS.find((p) => p.value === value)?.label ?? value
}
