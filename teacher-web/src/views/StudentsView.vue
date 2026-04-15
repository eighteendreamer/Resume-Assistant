<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue'
import {
  NButton,
  NDataTable,
  NDrawer,
  NDrawerContent,
  NForm,
  NFormItem,
  NInput,
  NInputNumber,
  NModal,
  NProgress,
  NSelect,
  NSpace,
  NSpin,
  NTag,
  useMessage
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { createStudent, deleteStudent, fetchStages, fetchStudentDetail, fetchStudents, updateStudent } from '../api/client'
import { useAuthStore } from '../stores/auth'
import type { StageOption, StudentDetail, StudentFormPayload, StudentSummary } from '../types'

const auth = useAuthStore()
const message = useMessage()
const loading = ref(false)
const students = ref<StudentSummary[]>([])
const stages = ref<StageOption[]>([])
const keyword = ref('')
const modalOpen = ref(false)
const saving = ref(false)
const editingStudentId = ref<number | null>(null)
const detailOpen = ref(false)
const detailLoading = ref(false)
const detail = ref<StudentDetail | null>(null)

const formValue = reactive<StudentFormPayload>({
  teacherId: auth.teacher?.teacherId ?? 0,
  userName: '',
  userAccount: '',
  userPassword: '',
  stageId: 1,
  age: null,
  gender: '',
  specialties: '',
  hobbies: ''
})

const filteredStudents = computed(() => {
  const key = keyword.value.trim().toLowerCase()
  if (!key) return students.value
  return students.value.filter((student) =>
    [student.userName, student.userAccount, student.currentStageName]
      .filter(Boolean)
      .some((item) => String(item).toLowerCase().includes(key))
  )
})

const stageOptions = computed(() =>
  stages.value.map((stage) => ({ label: stage.stageName, value: stage.stageId }))
)

const columns: DataTableColumns<StudentSummary> = [
  { title: '学生', key: 'userName' },
  {
    title: '账号',
    key: 'userAccount',
    render: (row) => row.userAccount || '--'
  },
  {
    title: '当前进度',
    key: 'progressPercent',
    render: (row) =>
      h(NProgress, {
        type: 'line',
        percentage: row.progressPercent,
        indicatorPlacement: 'inside',
        height: 16,
        railColor: '#dbe8ff',
        color: '#2f6bff'
      })
  },
  { title: '当前阶段', key: 'currentStageName' },
  {
    title: '均分',
    key: 'averageScore',
    render: (row) =>
      h(
        NTag,
        { bordered: false, color: { color: '#e6f0ff', textColor: '#2f6bff' } },
        { default: () => `${row.averageScore} 分` }
      )
  },
  {
    title: '操作',
    key: 'actions',
    render: (row) =>
      h(
        NSpace,
        { size: 8 },
        {
          default: () => [
            h(
              NButton,
              { size: 'small', quaternary: true, type: 'primary', onClick: () => openDetail(row.userId) },
              { default: () => '详情' }
            ),
            h(
              NButton,
              { size: 'small', quaternary: true, onClick: () => openEdit(row) },
              { default: () => '编辑' }
            ),
            h(
              NButton,
              { size: 'small', quaternary: true, type: 'error', onClick: () => handleDelete(row) },
              { default: () => '删除' }
            )
          ]
        }
      )
  }
]

function resetForm() {
  formValue.teacherId = auth.teacher?.teacherId ?? 0
  formValue.userName = ''
  formValue.userAccount = ''
  formValue.userPassword = ''
  formValue.stageId = stages.value[0]?.stageId ?? 1
  formValue.age = null
  formValue.gender = ''
  formValue.specialties = ''
  formValue.hobbies = ''
}

async function loadData() {
  if (!auth.teacher) return
  loading.value = true
  try {
    const [studentList, stageList] = await Promise.all([fetchStudents(auth.teacher.teacherId), fetchStages()])
    students.value = studentList
    stages.value = stageList
    if (!formValue.stageId && stageList.length > 0) {
      formValue.stageId = stageList[0].stageId
    }
  } catch (error) {
    message.error(error instanceof Error ? error.message : '加载学生数据失败')
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingStudentId.value = null
  resetForm()
  modalOpen.value = true
}

function openEdit(student: StudentSummary) {
  editingStudentId.value = student.userId
  formValue.teacherId = auth.teacher?.teacherId ?? 0
  formValue.userName = student.userName
  formValue.userAccount = student.userAccount || ''
  formValue.userPassword = ''
  formValue.stageId = student.stageId || stages.value[0]?.stageId || 1
  formValue.age = student.age ?? null
  formValue.gender = student.gender || ''
  formValue.specialties = student.specialties || ''
  formValue.hobbies = student.hobbies || ''
  modalOpen.value = true
}

async function submitForm() {
  if (!auth.teacher) return
  if (!formValue.userName?.trim()) {
    message.warning('请输入学生姓名')
    return
  }

  saving.value = true
  try {
    if (editingStudentId.value) {
      await updateStudent(editingStudentId.value, formValue)
      message.success('学生信息已更新')
    } else {
      await createStudent(formValue)
      message.success('学生已新增')
    }
    modalOpen.value = false
    await loadData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function handleDelete(student: StudentSummary) {
  if (!auth.teacher) return
  if (!window.confirm(`确定删除学生“${student.userName}”吗？`)) return

  try {
    await deleteStudent(auth.teacher.teacherId, student.userId)
    message.success('学生已删除')
    if (detail.value?.summary.userId === student.userId) {
      detailOpen.value = false
      detail.value = null
    }
    await loadData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '删除失败')
  }
}

async function openDetail(studentId: number) {
  if (!auth.teacher) return
  detailOpen.value = true
  detailLoading.value = true
  try {
    detail.value = await fetchStudentDetail(auth.teacher.teacherId, studentId)
  } catch (error) {
    message.error(error instanceof Error ? error.message : '加载学生详情失败')
  } finally {
    detailLoading.value = false
  }
}

function openSubmission(url: string) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

onMounted(loadData)
</script>

<template>
  <div class="page-shell page-shell-fill">
    <div class="page-header">
      <div>
        <h1 class="page-title">学生管理</h1>
        <p class="page-caption">查看名下学生、维护基础信息，并快速识别需要优先跟进的对象。</p>
      </div>
      <n-space>
        <n-input v-model:value="keyword" placeholder="搜索姓名 / 账号 / 阶段" clearable />
        <n-button type="primary" @click="openCreate">新增学生</n-button>
      </n-space>
    </div>

    <section class="surface table-surface">
      <n-data-table :bordered="false" :columns="columns" :data="filteredStudents" :loading="loading" />
    </section>

    <n-modal
      v-model:show="modalOpen"
      preset="card"
      :title="editingStudentId ? '编辑学生' : '新增学生'"
      style="width: min(92vw, 560px)"
    >
      <n-form label-placement="top" :model="formValue">
        <div class="form-grid">
          <n-form-item label="学生姓名">
            <n-input v-model:value="formValue.userName" />
          </n-form-item>
          <n-form-item label="账号">
            <n-input v-model:value="formValue.userAccount" />
          </n-form-item>
          <n-form-item label="密码">
            <n-input v-model:value="formValue.userPassword" type="password" show-password-on="click" />
          </n-form-item>
          <n-form-item label="当前阶段">
            <n-select v-model:value="formValue.stageId" :options="stageOptions" />
          </n-form-item>
          <n-form-item label="年龄">
            <n-input-number v-model:value="formValue.age" style="width: 100%" />
          </n-form-item>
          <n-form-item label="性别">
            <n-input v-model:value="formValue.gender" />
          </n-form-item>
        </div>
        <n-form-item label="特长">
          <n-input v-model:value="formValue.specialties" />
        </n-form-item>
        <n-form-item label="爱好">
          <n-input v-model:value="formValue.hobbies" />
        </n-form-item>
      </n-form>

      <template #action>
        <n-space justify="end">
          <n-button @click="modalOpen = false">取消</n-button>
          <n-button type="primary" :loading="saving" @click="submitForm">保存</n-button>
        </n-space>
      </template>
    </n-modal>

    <n-drawer v-model:show="detailOpen" :width="560">
      <n-drawer-content title="学生详情" closable>
        <n-spin :show="detailLoading">
          <template v-if="detail">
            <section class="detail-block">
              <div class="detail-topline">
                <div>
                  <h3>{{ detail.summary.userName }}</h3>
                  <p>{{ detail.summary.currentStageName }} · 平均分 {{ detail.summary.averageScore }}</p>
                </div>
                <n-tag :bordered="false" :color="{ color: '#e6f0ff', textColor: '#2f6bff' }">
                  进度 {{ detail.summary.progressPercent }}%
                </n-tag>
              </div>
              <div class="detail-meta">
                <span>账号：{{ detail.summary.userAccount || '--' }}</span>
                <span>年龄：{{ detail.summary.age ?? '--' }}</span>
                <span>性别：{{ detail.summary.gender || '--' }}</span>
              </div>
            </section>

            <section class="detail-block">
              <div class="detail-section-title">阶段完成情况</div>
              <div class="stage-list">
                <div v-for="stage in detail.stages" :key="stage.stageId" class="stage-row">
                  <div>
                    <div class="stage-name">{{ stage.stageName }}</div>
                    <div class="stage-meta">{{ stage.progress || `${stage.completedCount}/${stage.totalCount}` }}</div>
                  </div>
                  <n-tag :type="stage.completed ? 'success' : 'warning'" size="small">
                    {{ stage.completed ? '已完成' : '进行中' }}
                  </n-tag>
                </div>
              </div>
            </section>

            <section class="detail-block">
              <div class="detail-section-title">最近提交文档</div>
              <div class="submission-list">
                <div v-for="item in detail.submissions" :key="item.attachmentId" class="submission-row">
                  <div>
                    <div class="stage-name">{{ item.stageName }}</div>
                    <div class="stage-meta">{{ item.attachmentName }}</div>
                  </div>
                  <a class="open-link" href="" @click.prevent="openSubmission(item.attachmentUrl)">查看文件</a>
                </div>
              </div>
            </section>
          </template>
        </n-spin>
      </n-drawer-content>
    </n-drawer>
  </div>
</template>

<style scoped>
.table-surface {
  padding: 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.table-surface :deep(.n-data-table) {
  flex: 1;
}

.table-surface :deep(.n-data-table-wrapper) {
  min-height: 100%;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 16px;
}

.detail-block {
  padding: 18px 0;
  border-bottom: 1px solid rgba(47, 107, 255, 0.10);
}

.detail-block:last-child {
  border-bottom: 0;
}

.detail-topline {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.detail-topline h3 {
  margin: 0;
  font-size: 24px;
}

.detail-topline p,
.detail-meta,
.stage-meta {
  color: var(--text-soft);
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-top: 12px;
  font-size: 13px;
}

.detail-section-title {
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 700;
}

.stage-list,
.submission-list {
  display: grid;
  gap: 10px;
}

.stage-row,
.submission-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 14px;
  border: 1px solid rgba(47, 107, 255, 0.10);
  border-radius: 16px;
  background: rgba(243, 247, 255, 0.88);
}

.stage-name {
  font-weight: 600;
}

.open-link {
  color: var(--accent);
  font-size: 13px;
}

@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
