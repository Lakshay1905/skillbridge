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
  | 'ANSWERED'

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
  averageRating: number
  reviewCount: number
  answerCount: number
  acceptedAnswerCount: number
}

export type MatchRelation = 'NONE' | 'REQUEST_SENT' | 'REQUEST_RECEIVED'

export interface MatchSkill {
  id: number
  name: string
  level: ProficiencyLevel | null
}

export interface MessageResponse {
  message: string
  resetPath: string | null
}

export interface Match {
  userId: number
  name: string
  city: string | null
  bio: string | null
  score: number
  averageRating: number
  reviewCount: number
  relation: MatchRelation
  theyCanTeachMe: MatchSkill[]
  iCanTeachThem: MatchSkill[]
}

export interface UserSummary {
  id: number
  name: string
  city: string | null
}

export interface ExchangeRequest {
  id: number
  sender: UserSummary
  receiver: UserSummary
  offeredSkill: Skill
  wantedSkill: Skill
  message: string | null
  status: Status
  createdAt: string
  exchangeId: number | null
}

export interface Progress {
  goalsDone: number
  goalsTotal: number
  sessionsDone: number
  sessionsTotal: number
}

export interface ExchangeSummary {
  id: number
  status: Status
  startDate: string
  endDate: string | null
  partner: UserSummary
  iTeach: Skill
  iLearn: Skill
  progress: Progress
}

export interface Goal {
  id: number
  title: string
  description: string | null
  targetDate: string | null
  status: Status
  owner: UserSummary
}

export interface SessionItem {
  id: number
  topic: string
  description: string | null
  scheduledAt: string
  durationMinutes: number
  meetingLink: string | null
  status: Status
  skill: Skill | null
  teacher: UserSummary | null
}

export interface Review {
  id: number
  reviewer: UserSummary
  reviewee: UserSummary
  rating: number
  feedback: string | null
  createdAt: string
}

export interface ExchangeDetail extends ExchangeSummary {
  goals: Goal[]
  sessions: SessionItem[]
  reviews: Review[]
}

export interface UpcomingSession {
  id: number
  topic: string
  scheduledAt: string
  durationMinutes: number
  meetingLink: string | null
  exchangeId: number
  partner: UserSummary
  skill: Skill | null
  teacher: UserSummary | null
}

export interface QuestionSummary {
  id: number
  title: string
  excerpt: string
  skill: Skill
  author: UserSummary
  createdAt: string
  answerCount: number
  answered: boolean
}

export interface Answer {
  id: number
  body: string
  author: UserSummary
  createdAt: string
  votes: number
  votedByMe: boolean
  accepted: boolean
}

export interface QuestionDetail {
  id: number
  title: string
  body: string
  skill: Skill
  author: UserSummary
  createdAt: string
  answers: Answer[]
}
