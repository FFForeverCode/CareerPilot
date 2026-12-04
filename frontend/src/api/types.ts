export interface ApiResult<T = unknown> {
  success: boolean
  message: string
  data: T | null
  code?: number
}

export type Role = 'student' | 'teacher' | 'admin'

export interface UserInfo {
  id: number
  studentNo: string
  realName: string
  role: Role
  status?: number
}

export interface LoginData {
  token: string
  user: UserInfo
}

export interface ProfileForm {
  name: string
  grade: string
  major: string
  preference: string
  rankBand: string
  gender: string
  className: string
  phone: string
  email: string
  city: string
  intro: string
}

export interface ProfileData {
  profile: Partial<ProfileForm> & { completeFlag: number }
  phoneMasked: string
  missing?: string[]
  completeFlag?: number
  message?: string
}

export interface AssessmentResult {
  id: number
  scores: Record<string, number>
  top1: string
  top2: string
  tie: boolean
  createdAt?: string
  at?: string
}

export interface ChatSession {
  id: number
  title: string
  createdAt: string
}

export interface ChatMessage {
  id: number
  sender: 'user' | 'assistant'
  content: string
  mock: boolean
  createdAt?: string
  at?: string
}

export interface Announcement {
  id: number
  title: string
  content: string
  pinned: boolean | number
  offline?: boolean | number
  createdAt?: string
  at?: string
}

export interface PlanSummary {
  id: number
  createdAt: string
  source: 'mock' | 'model'
  hasComment: boolean
}

export interface PlanComment {
  content: string
  teacherName?: string
  createdAt?: string
  at?: string
}

export interface PlanDetail {
  plan: PlanSummary & { content: string }
  comment: PlanComment | null
  ownerName?: string
  teacherName?: string
}
