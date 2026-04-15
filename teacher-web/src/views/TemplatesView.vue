<script setup lang="ts">
import { computed, h, onMounted, ref } from 'vue'
import { NButton, NDataTable, NSelect, NSpace, NTag, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { deleteTemplate, fetchStages, fetchTemplates, uploadTemplate } from '../api/client'
import { useAuthStore } from '../stores/auth'
import type { StageOption, TemplateFile } from '../types'

const auth = useAuthStore()
const message = useMessage()
const loading = ref(false)
const stages = ref<StageOption[]>([])
const templates = ref<TemplateFile[]>([])
const selectedStageId = ref<number | null>(null)
const selectedFile = ref<File | null>(null)
const uploadInput = ref<HTMLInputElement | null>(null)
const uploading = ref(false)

const stageOptions = computed(() => [
  { label: '全部阶段', value: null },
  ...stages.value.map((stage) => ({ label: stage.stageName, value: stage.stageId }))
])

const stageMap = computed<Record<number, string>>(() =>
  Object.fromEntries(stages.value.map((stage) => [stage.stageId, stage.stageName]))
)

const columns: DataTableColumns<TemplateFile> = [
  { title: '文件名', key: 'attachmentName' },
  {
    title: '阶段',
    key: 'stageId',
    render: (row) =>
      h(
        NTag,
        { bordered: false, color: { color: '#e6f0ff', textColor: '#2f6bff' } },
        { default: () => stageMap.value[row.stageId] || `阶段 ${row.stageId}` }
      )
  },
  { title: '大小', key: 'attachmentSize' },
  {
    title: '操作',
    key: 'actions',
    render: (row) =>
      h('div', { style: 'display:flex; gap:8px;' }, [
        h(
          NButton,
          { size: 'small', quaternary: true, type: 'primary', onClick: () => openTemplate(row.attachmentUrl) },
          { default: () => '打开' }
        ),
        h(
          NButton,
          { size: 'small', quaternary: true, type: 'error', onClick: () => removeTemplate(row) },
          { default: () => '删除' }
        )
      ])
  }
]

async function loadData() {
  if (!auth.teacher) return
  loading.value = true
  try {
    const [stageList, templateList] = await Promise.all([
      fetchStages(),
      fetchTemplates(auth.teacher.teacherId, selectedStageId.value)
    ])
    stages.value = stageList
    templates.value = templateList
  } catch (error) {
    message.error(error instanceof Error ? error.message : '加载模板失败')
  } finally {
    loading.value = false
  }
}

function openFilePicker() {
  uploadInput.value?.click()
}

function handleFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  selectedFile.value = input.files?.[0] || null
}

function openTemplate(url: string) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

async function handleUpload() {
  if (!auth.teacher) return
  if (!selectedStageId.value) {
    message.warning('请先选择阶段')
    return
  }
  if (!selectedFile.value) {
    message.warning('请选择要上传的模板文件')
    return
  }

  uploading.value = true
  try {
    await uploadTemplate(auth.teacher.teacherId, selectedStageId.value, selectedFile.value)
    message.success('模板上传成功')
    selectedFile.value = null
    if (uploadInput.value) uploadInput.value.value = ''
    await loadData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '模板上传失败')
  } finally {
    uploading.value = false
  }
}

async function removeTemplate(template: TemplateFile) {
  if (!auth.teacher) return
  if (!window.confirm(`确定删除模板“${template.attachmentName}”吗？`)) return

  try {
    await deleteTemplate(auth.teacher.teacherId, template.attachmentId)
    message.success('模板已删除')
    await loadData()
  } catch (error) {
    message.error(error instanceof Error ? error.message : '删除模板失败')
  }
}

onMounted(loadData)
</script>

<template>
  <div class="page-shell page-shell-fill">
    <div class="page-header">
      <div>
        <h1 class="page-title">模板附件</h1>
        <p class="page-caption">维护各阶段参考模板，供学生端下载和提交前对照使用。</p>
      </div>
      <n-space>
        <n-select v-model:value="selectedStageId" :options="stageOptions" style="width: 180px" @update:value="loadData" />
        <n-button secondary @click="openFilePicker">选择文件</n-button>
        <n-button type="primary" :loading="uploading" @click="handleUpload">上传模板</n-button>
      </n-space>
    </div>

    <section class="surface upload-surface">
      <div class="upload-copy">
        <strong>当前待上传：</strong>
        <span>{{ selectedFile?.name || '尚未选择文件' }}</span>
      </div>
      <input ref="uploadInput" type="file" class="hidden-input" @change="handleFileChange" />
    </section>

    <section class="surface table-surface">
      <n-data-table :bordered="false" :columns="columns" :data="templates" :loading="loading" />
    </section>
  </div>
</template>

<style scoped>
.upload-surface,
.table-surface {
  padding: 16px;
}

.upload-surface {
  margin-bottom: 18px;
}

.table-surface {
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

.upload-copy {
  display: flex;
  gap: 8px;
  color: var(--text-soft);
}

.hidden-input {
  display: none;
}
</style>
