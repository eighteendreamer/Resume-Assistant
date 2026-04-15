<script setup lang="ts">
import { computed, h, onMounted, reactive, ref } from 'vue'
import {
  NButton,
  NDataTable,
  NDrawer,
  NDrawerContent,
  NInput,
  NInputNumber,
  NSelect,
  NSpace,
  NTag,
  useMessage
} from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { fetchReviews, fetchStages, fetchStudents, saveReview } from '../api/client'
import { useAuthStore } from '../stores/auth'
import type { ReviewItem, StageOption, StudentSummary } from '../types'

const auth = useAuthStore()
const message = useMessage()
const loading = ref(false)
const reviews = ref<ReviewItem[]>([])
const students = ref<StudentSummary[]>([])
const stages = ref<StageOption[]>([])
const drawerOpen = ref(false)
const saving = ref(false)
const selectedReview = ref<ReviewItem | null>(null)

const filters = reactive<{
  studentId: number | null
  stageId: number | null
}>({
  studentId: null,
  stageId: null
})

const reviewForm = reactive({
  score: 85 as number | null,
  comment: ''
})

const studentOptions = computed(() => [
  { label: '全部学生', value: null },
  ...students.value.map((student) => ({ label: student.userName, value: student.userId }))
])

const stageOptions = computed(() => [
  { label: '全部阶段', value: null },
  ...stages.value.map((stage) => ({ label: stage.stageName, value: stage.stageId }))
])

const pendingCount = computed(() => reviews.value.filter((item) => item.reviewScore == null).length)

const columns: DataTableColumns<ReviewItem> = [
  { title: '学生', key: 'studentName' },
  {
    title: '阶段',
    key: 'stageName',
    render: (row) =>
      h(
        NTag,
        { bordered: false, color: { color: '#e6f0ff', textColor: '#2f6bff' } },
        { default: () => row.stageName }
      )
  },
  { title: '文件名', key: 'attachmentName' },
  {
    title: '教师评分',
    key: 'reviewScore',
    render: (row) =>
      row.reviewScore == null
        ? h(
            NTag,
            { bordered: false, color: { color: '#ffe7eb', textColor: '#d94b5c' } },
            { default: () => '待评阅' }
          )
        : h(
            NTag,
            { bordered: false, color: { color: '#e6f0ff', textColor: '#2f6bff' } },
            { default: () => `${row.reviewScore} 分` }
          )
  },
  {
    title: '操作',
    key: 'actions',
    render: (row) =>
      h(
        NButton,
        { quaternary: true, type: 'primary', onClick: () => openReview(row) },
        { default: () => '评阅文档' }
      )
  }
]

async function loadData() {
  if (!auth.teacher) return
  loading.value = true
  try {
    const [reviewList, studentList, stageList] = await Promise.all([
      fetchReviews(auth.teacher.teacherId, filters),
      fetchStudents(auth.teacher.teacherId),
      fetchStages()
    ])
    reviews.value = reviewList
    students.value = studentList
    stages.value = stageList
  } catch (error) {
    message.error(error instanceof Error ? error.message : '加载评阅列表失败')
  } finally {
    loading.value = false
  }
}

function openReview(item: ReviewItem) {
  selectedReview.value = item
  reviewForm.score = item.reviewScore ?? 85
  reviewForm.comment = item.reviewComment || ''
  drawerOpen.value = true
}

function openAttachment(url: string) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

async function submitReview() {
  if (!auth.teacher || !selectedReview.value || reviewForm.score == null) return
  saving.value = true
  try {
    await saveReview({
      teacherId: auth.teacher.teacherId,
      attachmentId: selectedReview.value.attachmentId,
      score: reviewForm.score,
      comment: reviewForm.comment
    })
    message.success('评阅已保存')
    drawerOpen.value = false
    await loadData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '保存评阅失败')
  } finally {
    saving.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page-shell page-shell-fill">
    <div class="page-header">
      <div>
        <h1 class="page-title">过程评阅</h1>
        <p class="page-caption">对开题报告、任务书、论文初稿等过程性文档进行评分并填写评语。</p>
      </div>
      <n-space>
        <n-select v-model:value="filters.studentId" :options="studentOptions" style="width: 180px" />
        <n-select v-model:value="filters.stageId" :options="stageOptions" style="width: 180px" />
        <n-button tertiary type="primary" @click="loadData">筛选</n-button>
      </n-space>
    </div>

    <div class="metric-grid review-metrics">
      <div class="surface review-metric">
        <div class="metric-label">提交文档</div>
        <div class="metric-value">{{ reviews.length }}</div>
        <div class="metric-hint">当前筛选条件下的文档总数</div>
      </div>
      <div class="surface review-metric">
        <div class="metric-label">待评数量</div>
        <div class="metric-value">{{ pendingCount }}</div>
        <div class="metric-hint">尚未填写人工评语的过程文档</div>
      </div>
    </div>

    <section class="surface table-surface">
      <n-data-table :bordered="false" :columns="columns" :data="reviews" :loading="loading" />
    </section>

    <n-drawer v-model:show="drawerOpen" :width="520">
      <n-drawer-content title="文档评阅" closable>
        <template v-if="selectedReview">
          <section class="review-block">
            <div class="review-head">
              <div>
                <h3>{{ selectedReview.attachmentName }}</h3>
                <p>{{ selectedReview.studentName }} · {{ selectedReview.stageName }}</p>
              </div>
              <n-button quaternary type="primary" @click="openAttachment(selectedReview.attachmentUrl)">
                打开原文档
              </n-button>
            </div>
          </section>

          <section class="review-block">
            <div class="review-form-title">评分</div>
            <n-input-number v-model:value="reviewForm.score" :min="0" :max="100" style="width: 100%" />
          </section>

          <section class="review-block">
            <div class="review-form-title">评语</div>
            <n-input
              v-model:value="reviewForm.comment"
              type="textarea"
              :autosize="{ minRows: 6, maxRows: 10 }"
              placeholder="输入教师评语，保存后会同步到学生端对应阶段。"
            />
          </section>
        </template>

        <template #footer>
          <n-space justify="end">
            <n-button @click="drawerOpen = false">取消</n-button>
            <n-button type="primary" :loading="saving" @click="submitReview">保存评阅</n-button>
          </n-space>
        </template>
      </n-drawer-content>
    </n-drawer>
  </div>
</template>

<style scoped>
.review-metrics {
  margin-bottom: 18px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.review-metric {
  padding: 18px;
}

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

.review-block {
  padding: 16px 0;
  border-bottom: 1px solid rgba(47, 107, 255, 0.10);
}

.review-block:last-child {
  border-bottom: 0;
}

.review-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 14px;
}

.review-head h3 {
  margin: 0;
  font-size: 22px;
}

.review-head p {
  margin: 8px 0 0;
  color: var(--text-soft);
}

.review-form-title {
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 700;
}

@media (max-width: 768px) {
  .review-metrics {
    grid-template-columns: 1fr;
  }

  .review-head {
    flex-direction: column;
  }
}
</style>
