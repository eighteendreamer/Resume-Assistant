<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { NButton, NDataTable, useMessage } from 'naive-ui'
import type { DataTableColumns } from 'naive-ui'
import { fetchDashboard } from '../api/client'
import ChartPanel from '../components/ChartPanel.vue'
import MetricTile from '../components/MetricTile.vue'
import { useAuthStore } from '../stores/auth'
import type { DashboardData, ReviewItem } from '../types'

const auth = useAuthStore()
const message = useMessage()
const loading = ref(false)
const dashboard = ref<DashboardData | null>(null)

const chartOption = computed(() => {
  const entries = Object.entries(dashboard.value?.stageDistribution || {})
  return {
    grid: { left: 20, right: 20, top: 20, bottom: 12, containLabel: true },
    xAxis: {
      type: 'value',
      splitLine: { lineStyle: { color: 'rgba(47, 107, 255, 0.08)' } }
    },
    yAxis: {
      type: 'category',
      data: entries.map(([label]) => label),
      axisTick: { show: false },
      axisLine: { show: false }
    },
    series: [
      {
        type: 'bar',
        data: entries.map(([, value]) => value),
        barWidth: 18,
        itemStyle: {
          borderRadius: [0, 12, 12, 0],
          color: '#2f6bff'
        }
      }
    ],
    tooltip: { trigger: 'axis' }
  }
})

const recentItems = computed<ReviewItem[]>(() => dashboard.value?.recentSubmissions || [])

const recentColumns: DataTableColumns<ReviewItem> = [
  { title: '学生', key: 'studentName' },
  { title: '阶段', key: 'stageName' },
  { title: '文件', key: 'attachmentName' },
  {
    title: '评分',
    key: 'reviewScore',
    render: (row) => (row.reviewScore == null ? '待评阅' : `${row.reviewScore} 分`)
  }
]

async function loadDashboard() {
  if (!auth.teacher) return
  loading.value = true
  try {
    dashboard.value = await fetchDashboard(auth.teacher.teacherId)
  } catch (error) {
    message.error(error instanceof Error ? error.message : '加载总览失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadDashboard)
</script>

<template>
  <div class="page-shell">
    <div class="page-header">
      <div>
        <h1 class="page-title">指导总览</h1>
        <p class="page-caption">先看整体情况，再决定今天优先跟进哪些学生和哪些阶段。</p>
      </div>
      <n-button tertiary type="primary" :loading="loading" @click="loadDashboard">刷新数据</n-button>
    </div>

    <div class="metric-grid">
      <MetricTile label="指导学生" :value="dashboard?.totalStudents ?? 0" hint="当前教师名下学生总数" />
      <MetricTile label="平均进度" :value="`${dashboard?.avgProgress ?? 0}%`" hint="按阶段完成率计算" />
      <MetricTile label="待评文档" :value="dashboard?.pendingReviews ?? 0" hint="尚未给出教师评价的过程文档" />
      <MetricTile label="模板数量" :value="dashboard?.templateCount ?? 0" hint="已上传的阶段模板文件" />
    </div>

    <div class="grid-two dashboard-grid" style="margin-top: 18px;">
      <section class="surface chart-surface">
        <div class="section-head">
          <div>
            <h2>学生所在阶段</h2>
            <p>按每位学生当前未完成的阶段进行归类。</p>
          </div>
        </div>
        <ChartPanel :option="chartOption" />
      </section>

      <section class="surface summary-surface">
        <div class="section-head">
          <div>
            <h2>状态概览</h2>
            <p>从教师视角快速判断当前指导节奏和待办压力。</p>
          </div>
        </div>
        <div class="summary-list">
          <div class="summary-item">
            <span>已完成全部阶段</span>
            <strong>{{ dashboard?.completedStudents ?? 0 }}</strong>
          </div>
          <div class="summary-item">
            <span>仍在推进中</span>
            <strong>{{ (dashboard?.totalStudents ?? 0) - (dashboard?.completedStudents ?? 0) }}</strong>
          </div>
          <div class="summary-item">
            <span>最近提交文档</span>
            <strong>{{ recentItems.length }}</strong>
          </div>
        </div>
      </section>
    </div>

    <section class="surface recent-surface">
      <div class="section-head">
        <div>
          <h2>最近提交</h2>
          <p>优先处理刚上传但还没有形成明确反馈的过程文档。</p>
        </div>
      </div>
      <n-data-table :bordered="false" :single-line="false" :columns="recentColumns" :data="recentItems" />
    </section>
  </div>
</template>

<style scoped>
.dashboard-grid {
  align-items: stretch;
}

.chart-surface,
.summary-surface,
.recent-surface {
  padding: 22px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 14px;
}

.section-head h2 {
  margin: 0;
  font-size: 20px;
}

.section-head p {
  margin: 6px 0 0;
  color: var(--text-soft);
  font-size: 13px;
}

.summary-list {
  display: grid;
  gap: 12px;
}

.summary-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 0;
  border-bottom: 1px solid rgba(47, 107, 255, 0.08);
}

.summary-item:last-child {
  border-bottom: 0;
}

.summary-item span {
  color: var(--text-soft);
}

.summary-item strong {
  font-size: 28px;
  font-weight: 700;
}

.recent-surface {
  margin-top: 18px;
}
</style>
