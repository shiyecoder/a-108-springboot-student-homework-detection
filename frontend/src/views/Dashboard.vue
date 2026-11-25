<template>
  <div class="dashboard" v-loading="loading" element-loading-text="加载中...">

    <!-- ==================== 管理员首页 ==================== -->
    <template v-if="isAdmin">
      <el-row :gutter="12" class="stat-row">
        <el-col :span="6" v-for="card in adminStatCards" :key="card.label">
          <div class="stat-card" :style="{ borderLeft: `3px solid ${card.color}` }">
            <div class="stat-icon" :style="{ background: card.color + '18', color: card.color }">
              <el-icon :size="24"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-number">{{ card.value }}</span>
              <span class="stat-label">{{ card.label }}</span>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="userPieOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="courseBarOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="trendLineOption" autoresize /></div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="gradeBarOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="detectionPieOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card">
            <div class="table-title">最近作业</div>
            <el-table :data="recentAssignments" size="small" stripe class="mini-table">
              <el-table-column prop="title" label="标题" show-overflow-tooltip />
              <el-table-column prop="courseName" label="课程" show-overflow-tooltip />
              <el-table-column label="截止" width="90">
                <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 教师首页 ==================== -->
    <template v-else-if="isTeacher">
      <el-row :gutter="12" class="stat-row">
        <el-col :span="6" v-for="card in teacherStatCards" :key="card.label">
          <div class="stat-card" :style="{ borderLeft: `3px solid ${card.color}` }">
            <div class="stat-icon" :style="{ background: card.color + '18', color: card.color }">
              <el-icon :size="24"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-number">{{ card.value }}</span>
              <span class="stat-label">{{ card.label }}</span>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="courseBarOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="gradeBarOption" autoresize /></div>
        </el-col>
        <el-col :span="8">
          <div class="chart-card"><v-chart class="chart" :option="trendLineOption" autoresize /></div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="12">
          <div class="chart-card"><v-chart class="chart" :option="detectionPieOption" autoresize /></div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card">
            <div class="table-title">最近作业</div>
            <el-table :data="recentAssignments" size="small" stripe class="mini-table">
              <el-table-column prop="title" label="标题" show-overflow-tooltip />
              <el-table-column prop="courseName" label="课程" show-overflow-tooltip />
              <el-table-column label="截止" width="90">
                <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </template>

    <!-- ==================== 学生首页 ==================== -->
    <template v-else>
      <el-row :gutter="12" class="stat-row">
        <el-col :span="6" v-for="card in studentStatCards" :key="card.label">
          <div class="stat-card" :style="{ borderLeft: `3px solid ${card.color}` }">
            <div class="stat-icon" :style="{ background: card.color + '18', color: card.color }">
              <el-icon :size="24"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-number">{{ card.value }}</span>
              <span class="stat-label">{{ card.label }}</span>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="12">
          <div class="chart-card"><v-chart class="chart" :option="studentGradeTrendOption" autoresize /></div>
        </el-col>
        <el-col :span="12">
          <div class="chart-card"><v-chart class="chart" :option="gradeBarOption" autoresize /></div>
        </el-col>
      </el-row>

      <el-row :gutter="12" class="chart-row">
        <el-col :span="24">
          <div class="chart-card table-card">
            <div class="table-title">待完成作业</div>
            <el-table :data="recentAssignments" size="small" stripe class="mini-table">
              <el-table-column prop="title" label="作业标题" show-overflow-tooltip />
              <el-table-column prop="courseName" label="所属课程" show-overflow-tooltip />
              <el-table-column label="截止时间" width="110">
                <template #default="{ row }">{{ formatDate(row.deadline) }}</template>
              </el-table-column>
              <el-table-column label="状态" width="80" align="center">
                <template #default="{ row }">
                  <el-tag size="small" :type="isOverdue(row.deadline) ? 'danger' : 'warning'">
                    {{ isOverdue(row.deadline) ? '已截止' : '进行中' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { User, Notebook, Document, Upload, TrendCharts, Clock } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart, BarChart, LineChart } from 'echarts/charts'
import {
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components'
import {
  getOverviewStats,
  getUserDistribution,
  getCourseStudentCount,
  getSubmissionTrend,
  getGradeDistribution,
  getDetectionStatus,
  getRecentAssignments,
  getTeacherOverview,
  getStudentOverview,
  getGradeTrend
} from '@/api/statistics'
import { useUserStore } from '@/store/user'

use([CanvasRenderer, PieChart, BarChart, LineChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

const COLORS = ['#1B3A5C', '#4A90D9', '#7FB5E0', '#3A8C8C', '#5B7B9A', '#2C5F8A']
const userStore = useUserStore()
const loading = ref(true)

const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const isTeacher = computed(() => userStore.userInfo?.roleId === 2)

const overview = reactive({ userCount: 0, courseCount: 0, assignmentCount: 0, submissionCount: 0 })
const teacherStats = reactive({ courseCount: 0, assignmentCount: 0, submissionCount: 0, pendingGradeCount: 0, studentCount: 0 })
const studentStats = reactive({ courseCount: 0, assignmentCount: 0, submittedCount: 0, pendingCount: 0, avgScore: 0 })

const userDistData = ref([])
const courseStudentData = ref([])
const trendData = ref([])
const gradeData = ref([])
const detectionStatusData = ref([])
const recentAssignments = ref([])
const studentGradeTrend = ref([])

const adminStatCards = computed(() => [
  { label: '用户总数', value: overview.userCount, icon: User, color: '#4A90D9' },
  { label: '课程总数', value: overview.courseCount, icon: Notebook, color: '#3A8C8C' },
  { label: '作业总数', value: overview.assignmentCount, icon: Document, color: '#5B7B9A' },
  { label: '提交总数', value: overview.submissionCount, icon: Upload, color: '#1B3A5C' }
])

const teacherStatCards = computed(() => [
  { label: '我的课程', value: teacherStats.courseCount, icon: Notebook, color: '#4A90D9' },
  { label: '发布作业', value: teacherStats.assignmentCount, icon: Document, color: '#3A8C8C' },
  { label: '学生人数', value: teacherStats.studentCount, icon: User, color: '#5B7B9A' },
  { label: '待批改', value: teacherStats.pendingGradeCount, icon: Clock, color: '#C45656' }
])

const studentStatCards = computed(() => [
  { label: '已选课程', value: studentStats.courseCount, icon: Notebook, color: '#4A90D9' },
  { label: '作业总数', value: studentStats.assignmentCount, icon: Document, color: '#3A8C8C' },
  { label: '待提交', value: studentStats.pendingCount, icon: Upload, color: '#C45656' },
  { label: '平均分', value: studentStats.avgScore, icon: TrendCharts, color: '#1B3A5C' }
])

const userPieOption = computed(() => ({
  title: { text: '用户角色分布', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 2, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
  color: COLORS,
  series: [{ type: 'pie', radius: ['32%', '58%'], center: ['50%', '52%'], itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }, label: { show: true, fontSize: 11, formatter: '{b}\n{d}%' }, data: userDistData.value }]
}))

const courseBarOption = computed(() => ({
  title: { text: '课程学生人数', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 10, right: 16, top: 32, bottom: 6, containLabel: true },
  xAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } }, axisLabel: { fontSize: 10 } },
  yAxis: { type: 'category', data: courseStudentData.value.map(d => d.name), axisLabel: { fontSize: 10, width: 60, overflow: 'truncate' }, axisTick: { show: false } },
  series: [{ type: 'bar', data: courseStudentData.value.map(d => d.value), barMaxWidth: 16, itemStyle: { color: '#4A90D9', borderRadius: [0, 3, 3, 0] } }]
}))

const trendLineOption = computed(() => ({
  title: { text: '近30天提交趋势', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'axis' },
  grid: { left: 8, right: 12, top: 32, bottom: 6, containLabel: true },
  xAxis: { type: 'category', data: trendData.value.map(d => d.date?.substring(5) || d.date), boundaryGap: false, axisLabel: { fontSize: 9, interval: 'auto', rotate: 30 }, axisTick: { show: false } },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } }, axisLabel: { fontSize: 10 } },
  series: [{ type: 'line', data: trendData.value.map(d => d.count), smooth: true, symbol: 'circle', symbolSize: 3, lineStyle: { color: '#4A90D9', width: 2 }, itemStyle: { color: '#4A90D9' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(74,144,217,0.3)' }, { offset: 1, color: 'rgba(74,144,217,0.02)' }] } } }]
}))

const gradeBarOption = computed(() => ({
  title: { text: '成绩分布', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 8, right: 12, top: 32, bottom: 6, containLabel: true },
  xAxis: { type: 'category', data: gradeData.value.map(d => d.range), axisLabel: { fontSize: 10 }, axisTick: { show: false } },
  yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } }, axisLabel: { fontSize: 10 } },
  series: [{ type: 'bar', data: gradeData.value.map(d => d.count), barMaxWidth: 28, itemStyle: { borderRadius: [3, 3, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#4A90D9' }, { offset: 1, color: '#7FB5E0' }] } } }]
}))

const detectionPieOption = computed(() => ({
  title: { text: '检测任务状态', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 2, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
  color: COLORS,
  series: [{ type: 'pie', radius: ['32%', '58%'], center: ['50%', '52%'], itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }, label: { show: true, fontSize: 11, formatter: '{b}\n{d}%' }, data: detectionStatusData.value }]
}))

const studentGradeTrendOption = computed(() => ({
  title: { text: '我的成绩趋势', left: 'center', top: 4, textStyle: { fontSize: 13, color: '#333' } },
  tooltip: { trigger: 'axis' },
  grid: { left: 8, right: 12, top: 32, bottom: 6, containLabel: true },
  xAxis: { type: 'category', data: studentGradeTrend.value.map(d => d.assignmentTitle || ''), axisLabel: { fontSize: 9, rotate: 20, width: 50, overflow: 'truncate' }, axisTick: { show: false } },
  yAxis: { type: 'value', min: 0, max: 100, splitLine: { lineStyle: { type: 'dashed', color: '#e8e8e8' } }, axisLabel: { fontSize: 10 } },
  series: [{ type: 'line', data: studentGradeTrend.value.map(d => d.score), smooth: true, symbol: 'circle', symbolSize: 5, lineStyle: { color: '#3A8C8C', width: 2 }, itemStyle: { color: '#3A8C8C' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(58,140,140,0.3)' }, { offset: 1, color: 'rgba(58,140,140,0.02)' }] } } }]
}))

function formatDate(val) {
  if (!val) return '-'
  return val.substring(0, 10)
}

function isOverdue(deadline) {
  if (!deadline) return false
  return new Date(deadline) < new Date()
}

onMounted(async () => {
  try {
    if (isAdmin.value) {
      const [statsRes, userDistRes, courseRes, trendRes, gradeRes, detStatusRes, assignRes] = await Promise.all([
        getOverviewStats().catch(() => ({ data: {} })),
        getUserDistribution().catch(() => ({ data: [] })),
        getCourseStudentCount().catch(() => ({ data: [] })),
        getSubmissionTrend(30).catch(() => ({ data: [] })),
        getGradeDistribution().catch(() => ({ data: [] })),
        getDetectionStatus().catch(() => ({ data: [] })),
        getRecentAssignments(6).catch(() => ({ data: [] }))
      ])
      const stats = statsRes.data || {}
      Object.assign(overview, {
        userCount: stats.userCount ?? 0,
        courseCount: stats.courseCount ?? 0,
        assignmentCount: stats.assignmentCount ?? 0,
        submissionCount: stats.submissionCount ?? 0
      })
      userDistData.value = userDistRes.data || []
      courseStudentData.value = courseRes.data || []
      trendData.value = trendRes.data || []
      gradeData.value = gradeRes.data || []
      detectionStatusData.value = detStatusRes.data || []
      recentAssignments.value = assignRes.data || []

    } else if (isTeacher.value) {
      const [teacherRes, courseRes, trendRes, gradeRes, detStatusRes, assignRes] = await Promise.all([
        getTeacherOverview().catch(() => ({ data: {} })),
        getCourseStudentCount().catch(() => ({ data: [] })),
        getSubmissionTrend(30).catch(() => ({ data: [] })),
        getGradeDistribution().catch(() => ({ data: [] })),
        getDetectionStatus().catch(() => ({ data: [] })),
        getRecentAssignments(6).catch(() => ({ data: [] }))
      ])
      const ts = teacherRes.data || {}
      Object.assign(teacherStats, {
        courseCount: ts.courseCount ?? 0,
        assignmentCount: ts.assignmentCount ?? 0,
        submissionCount: ts.submissionCount ?? 0,
        pendingGradeCount: ts.pendingGradeCount ?? 0,
        studentCount: ts.studentCount ?? 0
      })
      courseStudentData.value = courseRes.data || []
      trendData.value = trendRes.data || []
      gradeData.value = gradeRes.data || []
      detectionStatusData.value = detStatusRes.data || []
      recentAssignments.value = assignRes.data || []

    } else {
      const userId = userStore.userInfo?.id
      const [studentRes, gradeRes, trendRes, assignRes] = await Promise.all([
        getStudentOverview().catch(() => ({ data: {} })),
        getGradeDistribution().catch(() => ({ data: [] })),
        getGradeTrend({ studentId: userId }).catch(() => ({ data: [] })),
        getRecentAssignments(8).catch(() => ({ data: [] }))
      ])
      const ss = studentRes.data || {}
      Object.assign(studentStats, {
        courseCount: ss.courseCount ?? 0,
        assignmentCount: ss.assignmentCount ?? 0,
        submittedCount: ss.submittedCount ?? 0,
        pendingCount: ss.pendingCount ?? 0,
        avgScore: ss.avgScore ?? 0
      })
      gradeData.value = gradeRes.data || []
      studentGradeTrend.value = trendRes.data || []
      recentAssignments.value = assignRes.data || []
    }
  } finally {
    loading.value = false
  }
})
</script>

<style lang="scss" scoped>
.dashboard {
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.stat-row {
  margin-bottom: 10px;
  flex-shrink: 0;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 12px 14px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  transition: box-shadow 0.25s, transform 0.25s;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #1B3A5C;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: #8c939d;
  margin-top: 2px;
}

.chart-row {
  margin-bottom: 10px;
  flex: 1;
  min-height: 0;
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chart {
  width: 100%;
  flex: 1;
  min-height: 0;
}

.table-title {
  font-size: 13px;
  font-weight: 600;
  color: #333;
  text-align: center;
  padding: 4px 0 2px;
  flex-shrink: 0;
}

.table-card {
  padding: 6px 10px;
}

.mini-table {
  flex: 1;
  min-height: 0;
}

:deep(.mini-table) {
  .el-table__header th {
    font-size: 12px;
    padding: 3px 0;
    background: #f8f9fb;
  }
  .el-table__body td {
    font-size: 12px;
    padding: 4px 0;
  }
}
</style>
