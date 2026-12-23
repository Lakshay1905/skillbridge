export interface User {
  id: number
  name: string
  email: string
  bio: string | null
  city: string | null
}

export interface AuthResponse {
  token: string
  user: User
}

export type Status =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'ACTIVE'
  | 'COMPLETED'
  | 'SCHEDULED'
  | 'DONE'
  | 'CANCELLED'

export type SkillType = 'OFFERED' | 'WANTED'
export type ProficiencyLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT'

export interface Skill {
  id: number
  name: string
  category: string | null
  description: string | null
}

export interface UserSkill {
  id: number
  skill: Skill
  type: SkillType
  proficiency: ProficiencyLevel
}

export interface PublicProfile {
  id: number
  name: string
  city: string | null
  bio: string | null
  offered: UserSkill[]
  wanted: UserSkill[]
}

export interface MessageResponse {
  message: string
  resetPath: string | null
}

export interface UserSummary {
  id: number
  name: string
  city: string | null
}

