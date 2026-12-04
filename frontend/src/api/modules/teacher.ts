import { API } from '@/mock/api.js'
import { request, useMock } from '../client'
import { fromMock } from '../mockAdapter'
import type { ApiResult, AssessmentResult, PlanSummary } from '../types'

export interface TeacherStudent {
  id: number
  name: string
  studentNo: string
  grade?: string
  major?: string
  completeFlag?: number
  planCount?: number
}

interface StudentDetail {
  student: TeacherStudent
  profile: Pick<TeacherStudent, 'grade' | 'major' | 'completeFlag'>
  latest: AssessmentResult | null
  plans: (PlanSummary & { comment?: string; preview?: string })[]
}

export async function searchStudents(keyword: string): Promise<ApiResult<{ list: TeacherStudent[] }>> {
  if (useMock) return fromMock(API.teacherSearch(keyword))
  const result = await request<(Omit<TeacherStudent, 'name'> & { realName: string })[]>('GET', '/teacher/students', undefined, { keyword })
  return { ...result, data: result.data && { list: result.data.map((row) => ({ ...row, name: row.realName })) } }
}

export async function getStudentDetail(student: TeacherStudent): Promise<ApiResult<StudentDetail>> {
  if (useMock) return fromMock(API.teacherStudentDetail(student.id))
  const [assessment, plans] = await Promise.all([
    request<AssessmentResult & { assessed: boolean }>('GET', `/teacher/students/${student.id}/assessment-summary`),
    request<PlanSummary[]>('GET', `/teacher/students/${student.id}/plans`),
  ])
  if (!assessment.success) return { ...assessment, data: null }
  if (!plans.success || !plans.data) return { ...plans, data: null }
  return {
    ...plans,
    data: {
      student,
      profile: { grade: student.grade, major: student.major, completeFlag: student.completeFlag },
      latest: assessment.data?.assessed ? assessment.data : null,
      plans: plans.data,
    },
  }
}
