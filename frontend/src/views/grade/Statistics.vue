<template>
  <!-- 成绩统计页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">成绩统计</h3>
    </div>

    <!-- 筛选区域 -->
    <div class="search-bar">
      <el-select
        v-model="selectedAssignmentId"
        placeholder="请选择作业"
        clearable
        style="min-width: 200px"
        @change="handleAssignmentChange"
      >
        <el-option
          v-for="item in assignmentOptions"
          :key="item.id"
          :label="item.title"
          :value="item.id"
        />
      </el-select>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-cards">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ stats.avgScore ?? '--' }}</div>
          <div class="stat-label">平均分</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ stats.maxScore ?? '--' }}</div>
          <div class="stat-label">最高分</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ stats.minScore ?? '--' }}</div>
          <div class="stat-label">最低分</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-value">{{ stats.gradedCount ?? '--' }}</div>
          <div class="stat-label">已批改人数</div>
        </div>
      </el-col>
    </el-row>

    <!-- 成绩分布图表 -->
    <div class="chart-container" v-loading="chartLoading">
      <h4 class="chart-title">成绩分布</h4>
      <div ref="chartRef" class="chart-area"></div>
    </div>

    <!-- 成绩趋势图表 -->
    <div class="chart-container trend-chart" v-loading="trendLoading">
      <h4 class="chart-title">成绩趋势分析</h4>
      <div class="trend-filter">
        <el-select
          v-model="selectedStudentId"
          placeholder="请选择学生（可选）"
          clearable
          filterable
          style="width: 240px"
          @change="fetchGradeTrend"
        >
          <el-option
            v-for="item in studentOptions"
            :key="item.id"
            :label="item.realName || item.username"
            :value="item.id"
          />
        </el-select>
      </div>
      <div ref="trendChartRef" class="chart-area"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getGradeStatistics, getGradeDistribution } from '@/api/grade'
import { getAllAssignments, getAssignmentList } from '@/api/assignment'
import { getUserList } from '@/api/user'
import { useUserStore } from '@/store/user'
import { getGradeTrend } from '@/api/statistics'

const userStore = useUserStore()

// 作业选项
const assignmentOptions = ref([])
const selectedAssignmentId = ref('')

// 统计数据
const stats = reactive({
  avgScore: null,
  maxScore: null,
  minScore: null,
  gradedCount: null
})

// 图表相关
const chartLoading = ref(false)
const chartRef = ref(null)
let chartInstance = null

// 成绩趋势相关
const trendLoading = ref(false)
const trendChartRef = ref(null)
let trendChartInstance = null
const selectedStudentId = ref('')
const studentOptions = ref([])

/** 获取学生列表（roleId=3 为学生角色） */
async function fetchStudentOptions() {
  try {
    const res = await getUserList({ pageNum: 1, pageSize: 9999, roleId: 3 })
    studentOptions.value = res.data?.records || res.data?.list || []
  } catch (err) {
    console.warn('获取学生列表失败', err)
  }
}

/** 获取作业选项 */
async function fetchAssignmentOptions() {
  try {
    const isAdminRole = userStore.userInfo?.roleId === 1
    const api = isAdminRole ? getAllAssignments : getAssignmentList
    const res = await api({ pageNum: 1, pageSize: 999 })
    assignmentOptions.value = res.data?.records || res.data?.list || []
  } catch (err) {
    ElMessage.error('获取作业列表失败')
  }
}

/** 选择作业后加载统计数据 */
async function handleAssignmentChange() {
  if (!selectedAssignmentId.value) {
    resetStats()
    clearChart()
    return
  }
  await fetchStatistics()
}

/** 获取统计数据 */
async function fetchStatistics() {
  chartLoading.value = true
  try {
    const res = await getGradeStatistics(selectedAssignmentId.value)
    const data = res.data || {}
    stats.avgScore = data.avgScore != null ? Number(data.avgScore).toFixed(1) : '--'
    stats.maxScore = data.maxScore ?? '--'
    stats.minScore = data.minScore ?? '--'
    stats.gradedCount = data.gradedCount ?? '--'

    const distRes = await getGradeDistribution(selectedAssignmentId.value)
    const distList = distRes.data || []
    const distribution = {}
    distList.forEach(item => {
      distribution[item.range] = item.count
    })
    renderChart(distribution)
  } catch (err) {
    ElMessage.error('获取统计数据失败')
  } finally {
    chartLoading.value = false
  }
}

/** 重置统计数据 */
function resetStats() {
  stats.avgScore = null
  stats.maxScore = null
  stats.minScore = null
  stats.gradedCount = null
}

/** 清空图表 */
function clearChart() {
  if (chartInstance) {
    chartInstance.clear()
  }
}

/** 渲染成绩分布图表 */
function renderChart(distribution) {
  nextTick(() => {
    if (!chartRef.value) return
    if (!chartInstance) {
      chartInstance = echarts.init(chartRef.value)
    }

    const ranges = ['0-59', '60-69', '70-79', '80-89', '90-100']
    const values = [
      distribution['0-59'] || 0,
      distribution['60-69'] || 0,
      distribution['70-79'] || 0,
      distribution['80-89'] || 0,
      distribution['90-100'] || 0
    ]

    const option = {
      tooltip: {
        trigger: 'axis',
        axisPointer: { type: 'shadow' }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: ranges,
        axisLabel: { color: '#606266' }
      },
      yAxis: {
        type: 'value',
        name: '人数',
        minInterval: 1,
        axisLabel: { color: '#606266' }
      },
      series: [{
        name: '人数',
        type: 'bar',
        data: values,
        barWidth: '50%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4A90D9' },
            { offset: 1, color: '#1B3A5C' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        label: {
          show: true,
          position: 'top',
          color: '#1B3A5C',
          fontWeight: 'bold'
        }
      }]
    }

    chartInstance.setOption(option)
  })
}

/** 获取成绩趋势数据 */
async function fetchGradeTrend() {
  trendLoading.value = true
  try {
    const params = {}
    if (selectedStudentId.value) params.studentId = selectedStudentId.value
    const res = await getGradeTrend(params)
    const data = res.data || []
    renderTrendChart(data)
  } catch (err) {
    ElMessage.error('获取成绩趋势失败')
  } finally {
    trendLoading.value = false
  }
}

/** 渲染成绩趋势折线图 */
function renderTrendChart(data) {
  nextTick(() => {
    if (!trendChartRef.value) return
    if (!trendChartInstance) {
      trendChartInstance = echarts.init(trendChartRef.value)
    }

    const titles = data.map(d => d.assignmentTitle || d.title || '')
    const scores = data.map(d => d.score)

    const option = {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
      xAxis: {
        type: 'category',
        data: titles,
        axisLabel: { color: '#606266', rotate: 20, fontSize: 11 },
        axisTick: { show: false }
      },
      yAxis: {
        type: 'value',
        name: '分数',
        min: 0,
        max: 100,
        axisLabel: { color: '#606266' }
      },
      series: [{
        name: '成绩',
        type: 'line',
        data: scores,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { color: '#4A90D9', width: 2 },
        itemStyle: { color: '#4A90D9' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(74,144,217,0.3)' },
            { offset: 1, color: 'rgba(74,144,217,0.02)' }
          ])
        },
        label: { show: true, position: 'top', color: '#1B3A5C', fontWeight: 'bold' }
      }]
    }

    trendChartInstance.setOption(option, true)
  })
}

/** 窗口大小变化时重绘图表 */
function handleResize() {
  chartInstance?.resize()
  trendChartInstance?.resize()
}

// 页面挂载
onMounted(() => {
  fetchAssignmentOptions()
  fetchStudentOptions()
  fetchGradeTrend()
  window.addEventListener('resize', handleResize)
})

// 页面卸载
onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
  if (trendChartInstance) {
    trendChartInstance.dispose()
    trendChartInstance = null
  }
})
</script>

<style lang="scss" scoped>
.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  background: linear-gradient(135deg, #f0f5fa 0%, #e8eef5 100%);
  border: 1px solid #d6e4f0;
  border-radius: 8px;
  padding: 20px;
  text-align: center;
  transition: box-shadow 0.3s;

  &:hover {
    box-shadow: 0 4px 12px rgba(27, 58, 92, 0.15);
  }

  .stat-value {
    font-size: 28px;
    font-weight: 700;
    color: #1B3A5C;
    line-height: 1.2;
  }

  .stat-label {
    font-size: 14px;
    color: #8c939d;
    margin-top: 8px;
  }
}

.chart-container {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;

  .chart-title {
    margin: 0 0 16px;
    font-size: 16px;
    color: #1B3A5C;
  }

  .chart-area {
    width: 100%;
    height: 400px;
  }
}

.trend-chart {
  margin-top: 20px;

  .trend-filter {
    margin-bottom: 16px;
  }
}
</style>
