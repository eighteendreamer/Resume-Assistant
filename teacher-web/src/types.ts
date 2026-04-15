export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

export interface Teacher {
  teacherId: number
  teacherName: string
  teacherAccount: string
  teacherTitle?: string
  teacherCollege?: string
  teacherPhone?: string
  role: string
}

export interface StageSnapshot {
  stageId: number
  stageName: string
  haveFile?: number
  score?: number | null
  arrangeMessage?: string | null
  progress?: string
  completedCount?: number
  totalCount?: number
  completed: boolean
}

export interface StudentSummary {
  userId: number
  userName: string
  userAccount?: string
  userImg?: string
  age?: number | null
  gender?: string | null
  specialties?: string | null
  hobbies?: string | null
  stageId?: number | null
  completedStages: number
  totalStages: number
  progressPercent: number
  currentStageName: string
  submittedCount: number
  averageScore: number
  stages: StageSnapshot[]
}

export interface StudentDetail {
  student: StudentSummary
  summary: StudentSummary
  stages: StageSnapshot[]
  submissions: ReviewItem[]
}

export interface DashboardData {
  teacher: Teacher
  totalStudents: number
  completedStudents: number
  avgProgress: number
  pendingReviews: number
  templateCount: number
  stageDistribution: Record<string, number>
  recentSubmissions: ReviewItem[]
}

export interface TemplateFile {
  attachmentId: number
  attachmentName: string
  attachmentSize: string
  attachmentType: string
  attachmentUrl: string
  stageId: number
  attachmentCategory: string
}

export interface ReviewItem {
  attachmentId: number
  attachmentName: string
  attachmentUrl: string
  attachmentSize: string
  attachmentType: string
  stageId: number
  stageName: string
  userId: number
  studentName: string
  studentAvatar?: string
  reviewScore?: number | null
  reviewComment?: string | null
  reviewTime?: string | null
  filePath?: string | null
}

export interface StageOption {
  stageId: number
  stageName: string
}

export interface StudentFormPayload {
  teacherId: number
  userName: string
  userAccount?: string
  userPassword?: string
  userImg?: string
  stageId?: number | null
  age?: number | null
  gender?: string | null
  specialties?: string | null
  hobbies?: string | null
}
