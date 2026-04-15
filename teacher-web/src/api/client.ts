import type {
  ApiResult,
  DashboardData,
  ReviewItem,
  StageOption,
  StudentDetail,
  StudentFormPayload,
  StudentSummary,
  Teacher,
  TemplateFile
} from '../types'

async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    headers: {
      ...(options?.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }),
      ...options?.headers
    },
    ...options
  })

  const payload = (await response.json()) as ApiResult<T> | T

  if (!response.ok) {
    const message =
      typeof payload === 'object' &&
      payload !== null &&
      'message' in payload &&
      typeof (payload as { message?: unknown }).message === 'string'
        ? (payload as { message: string }).message
        : 'Request failed'
    throw new Error(message)
  }

  if (
    typeof payload === 'object' &&
    payload !== null &&
    'code' in payload &&
    'data' in payload
  ) {
    const result = payload as ApiResult<T>
    if (result.code !== 200) {
      throw new Error(result.message || 'Request failed')
    }
    return result.data
  }

  return payload as T
}

export function loginTeacher(teacherAccount: string, teacherPassword: string) {
  return request<Teacher>('/teacher/login', {
    method: 'POST',
    body: JSON.stringify({ teacherAccount, teacherPassword })
  })
}

export function fetchDashboard(teacherId: number) {
  return request<DashboardData>(`/teacher/dashboard/${teacherId}`)
}

export function fetchStudents(teacherId: number) {
  return request<StudentSummary[]>(`/teacher/${teacherId}/students`)
}

export function fetchStudentDetail(teacherId: number, studentId: number) {
  return request<StudentDetail>(`/teacher/${teacherId}/students/${studentId}`)
}

export function createStudent(payload: StudentFormPayload) {
  return request<StudentSummary>('/teacher/students', {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function updateStudent(studentId: number, payload: StudentFormPayload) {
  return request<StudentSummary>(`/teacher/students/${studentId}`, {
    method: 'PUT',
    body: JSON.stringify(payload)
  })
}

export function deleteStudent(teacherId: number, studentId: number) {
  return request<null>(`/teacher/${teacherId}/students/${studentId}`, {
    method: 'DELETE'
  })
}

export function fetchTemplates(teacherId: number, stageId?: number | null) {
  const query = stageId ? `?stageId=${stageId}` : ''
  return request<TemplateFile[]>(`/teacher/${teacherId}/templates${query}`)
}

export function uploadTemplate(teacherId: number, stageId: number, file: File) {
  const formData = new FormData()
  formData.append('teacherId', String(teacherId))
  formData.append('stageId', String(stageId))
  formData.append('file', file)
  return request<TemplateFile>('/teacher/templates/upload', {
    method: 'POST',
    body: formData
  })
}

export function deleteTemplate(teacherId: number, attachmentId: number) {
  return request<null>(`/teacher/${teacherId}/templates/${attachmentId}`, {
    method: 'DELETE'
  })
}

export function fetchReviews(teacherId: number, filters?: { studentId?: number | null; stageId?: number | null }) {
  const params = new URLSearchParams()
  if (filters?.studentId) params.set('studentId', String(filters.studentId))
  if (filters?.stageId) params.set('stageId', String(filters.stageId))
  const query = params.toString() ? `?${params.toString()}` : ''
  return request<ReviewItem[]>(`/teacher/${teacherId}/reviews${query}`)
}

export function saveReview(payload: { teacherId: number; attachmentId: number; score: number; comment: string }) {
  return request<ReviewItem>('/teacher/reviews', {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function fetchStages() {
  return request<StageOption[]>('/stage/list')
}
