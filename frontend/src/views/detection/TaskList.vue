<template>
  <!-- 检测任务列表页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">检测任务</h3>
      <el-button type="primary" :icon="Plus" @click="handleStartDetection">发起检测</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-select
        v-model="queryParams.status"
        placeholder="请选择状态"
        clearable
        style="min-width: 200px"
        @change="handleSearch"
      >
        <el-option label="待处理" :value="0" />
        <el-option label="检测中" :value="1" />
        <el-option label="已完成" :value="2" />
        <el-option label="失败" :value="3" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 检测任务表格 -->
    <el-table v-loading="loading" :data="taskList" stripe border>
      <el-table-column prop="assignmentTitle" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="courseName" label="所属课程" show-overflow-tooltip />
      <el-table-column prop="threshold" label="检测阈值" align="center">
        <template #default="{ row }">
          {{ row.threshold }}%
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag :type="taskStatusTag(row.status)">{{ taskStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="开始时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column label="结束时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="resultCount" label="结果数" align="center" />
      <el-table-column label="操作" align="center">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button
              type="primary"
              link
              :icon="View"
              :disabled="row.status !== 2"
              @click="handleViewResults(row)"
            >查看结果</el-button>
            <el-button
              type="primary"
              link
              :icon="Document"
              :disabled="row.status !== 2"
              :loading="row._reportLoading"
              @click="handleGenerateReport(row)"
            >生成报告</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="queryParams.pageNum"
      v-model:page-size="queryParams.pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="fetchTaskList"
      @current-change="fetchTaskList"
    />

    <!-- 发起检测对话框 -->
    <el-dialog
      v-model="createDialogVisible"
      title="发起检测"
      width="480px"
      destroy-on-close
    >
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="选择作业" prop="assignmentId">
          <el-select
            v-model="createForm.assignmentId"
            placeholder="请选择作业"
            style="min-width: 200px; width: 100%"
          >
            <el-option
              v-for="item in assignmentOptions"
              :key="item.id"
              :label="item.title"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="检测阈值" prop="threshold">
          <el-input-number
            v-model="createForm.threshold"
            :min="0"
            :max="100"
            :step="5"
            style="width: 200px"
          />
          <span style="margin-left: 8px; color: #909399;">%</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="createLoading" @click="handleCreateSubmit">开始检测</el-button>
      </template>
    </el-dialog>

    <!-- 查看结果对话框 -->
    <el-dialog
      v-model="resultDialogVisible"
      title="检测结果"
      width="900px"
      destroy-on-close
    >
      <el-table v-loading="resultLoading" :data="resultList" stripe border>
        <el-table-column prop="studentNameA" label="学生A" show-overflow-tooltip />
        <el-table-column prop="studentNameB" label="学生B" show-overflow-tooltip />
        <el-table-column prop="fileNameA" label="文件A" show-overflow-tooltip />
        <el-table-column prop="fileNameB" label="文件B" show-overflow-tooltip />
        <el-table-column label="相似度" align="center">
          <template #default="{ row }">
            <div class="similarity-cell">
              <el-progress
                :percentage="Number(row.similarity) || 0"
                :stroke-width="10"
                :color="getSimilarityColor(row.similarity)"
                style="flex: 1"
              />
              <span class="similarity-text">{{ row.similarity }}%</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="检测类型" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.detectionType || '文本比对' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <el-button type="primary" link :icon="View" @click="handleViewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 双栏对比详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="相似度对比详情"
      width="960px"
      destroy-on-close
    >
      <div v-loading="detailLoading" class="compare-content">
        <!-- 顶部信息栏 -->
        <div class="compare-header">
          <el-tag :type="detailData.similarity >= 80 ? 'danger' : detailData.similarity >= 50 ? 'warning' : 'success'" size="large">
            相似度：{{ detailData.similarity }}%
          </el-tag>
          <el-tag type="info">{{ detailData.detectionType || '文本比对' }}</el-tag>
        </div>

        <!-- 双栏对比区域 -->
        <div class="compare-panels">
          <div class="compare-panel">
            <div class="panel-header panel-header-a">
              <span class="panel-label">学生A</span>
              <span class="panel-name">{{ detailData.studentNameA }}</span>
              <span class="panel-file">{{ detailData.fileNameA }}</span>
            </div>
            <div class="panel-body" v-html="highlightContent(detailData.contentA || '暂无内容预览')"></div>
          </div>
          <div class="compare-divider">
            <div class="divider-line"></div>
            <el-icon class="divider-icon"><Switch /></el-icon>
            <div class="divider-line"></div>
          </div>
          <div class="compare-panel">
            <div class="panel-header panel-header-b">
              <span class="panel-label">学生B</span>
              <span class="panel-name">{{ detailData.studentNameB }}</span>
              <span class="panel-file">{{ detailData.fileNameB }}</span>
            </div>
            <div class="panel-body" v-html="highlightContent(detailData.contentB || '暂无内容预览')"></div>
          </div>
        </div>

        <!-- AI 分析详情 -->
        <div v-if="detailData.detail" class="compare-detail">
          <h4>AI 分析结果</h4>
          <pre>{{ detailData.detail }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search, Refresh, View, Document, Switch } from '@element-plus/icons-vue'
import { getDetectionTaskList, createDetection, getDetectionDetail, getCompareDetail, generateReport } from '@/api/detection'
import { getAllAssignments, getAssignmentList } from '@/api/assignment'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/dateFormat'

const userStore = useUserStore()

// 加载状态
const loading = ref(false)
const createLoading = ref(false)
const resultLoading = ref(false)
const detailLoading = ref(false)

// 任务列表数据
const taskList = ref([])
const total = ref(0)

// 作业选项
const assignmentOptions = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  status: null
})

// 发起检测对话框
const createDialogVisible = ref(false)
const createFormRef = ref(null)
const createForm = reactive({
  assignmentId: '',
  threshold: 80
})
const createRules = {
  assignmentId: [{ required: true, message: '请选择作业', trigger: 'change' }],
  threshold: [{ required: true, message: '请设置检测阈值', trigger: 'change' }]
}

// 查看结果对话框
const resultDialogVisible = ref(false)
const resultList = ref([])

// 详情对话框
const detailDialogVisible = ref(false)
const detailData = reactive({
  studentNameA: '',
  studentNameB: '',
  fileNameA: '',
  fileNameB: '',
  similarity: 0,
  detectionType: '',
  detail: '',
  contentA: '',
  contentB: ''
})

/** 任务状态标签颜色 */
function taskStatusTag(status) {
  const map = { 0: 'info', 1: '', 2: 'success', 3: 'danger' }
  return map[status] || 'info'
}

/** 任务状态标签文字 */
function taskStatusLabel(status) {
  const map = { 0: '待处理', 1: '检测中', 2: '已完成', 3: '失败' }
  return map[status] || '未知'
}

/** 根据相似度获取颜色 */
function getSimilarityColor(similarity) {
  const val = Number(similarity) || 0
  if (val >= 80) return '#f56c6c'
  if (val >= 50) return '#e6a23c'
  return '#4A90D9'
}

/** 获取检测任务列表 */
async function fetchTaskList() {
  loading.value = true
  try {
    const res = await getDetectionTaskList(queryParams)
    taskList.value = (res.data?.records || res.data?.list || []).map(item => ({
      ...item,
      _reportLoading: false
    }))
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取检测任务列表失败')
  } finally {
    loading.value = false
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

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  fetchTaskList()
}

/** 重置 */
function handleReset() {
  queryParams.status = null
  queryParams.pageNum = 1
  fetchTaskList()
}

/** 打开发起检测对话框 */
function handleStartDetection() {
  createForm.assignmentId = ''
  createForm.threshold = 80
  createDialogVisible.value = true
}

/** 提交创建检测 */
async function handleCreateSubmit() {
  if (!createFormRef.value) return
  await createFormRef.value.validate()
  createLoading.value = true
  try {
    await createDetection(createForm)
    ElMessage.success('检测任务已创建，正在后台执行中，请稍后刷新查看结果')
    createDialogVisible.value = false
    fetchTaskList()
    startAutoRefresh()
  } catch (err) {
    // error already handled by interceptor
  } finally {
    createLoading.value = false
  }
}

/** 自动轮询刷新任务列表（检测中的任务完成后停止） */
let refreshTimer = null
function startAutoRefresh() {
  stopAutoRefresh()
  refreshTimer = setInterval(async () => {
    await fetchTaskList()
    const hasRunning = taskList.value.some(t => t.status === 1)
    if (!hasRunning) {
      stopAutoRefresh()
      ElMessage.success('检测任务已完成')
    }
  }, 5000)
}
function stopAutoRefresh() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

/** 查看检测结果 */
async function handleViewResults(row) {
  resultDialogVisible.value = true
  resultLoading.value = true
  try {
    const res = await getDetectionDetail(row.id)
    resultList.value = res.data?.results || res.data || []
  } catch (err) {
    ElMessage.error('获取检测结果失败')
  } finally {
    resultLoading.value = false
  }
}

/** 对文本内容进行关键词高亮（标记相似片段） */
function highlightContent(text) {
  if (!text || text === '暂无内容预览') return '<span class="no-content">暂无内容预览</span>'
  let escaped = text.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
  if (detailData.similarity >= 50) {
    const lines = escaped.split('\n')
    return lines.map(line => {
      if (line.trim().length > 10) {
        return `<span class="highlight-line">${line}</span>`
      }
      return line
    }).join('\n')
  }
  return escaped
}

/** 查看相似度详情 */
async function handleViewDetail(row) {
  detailDialogVisible.value = true
  detailLoading.value = true
  try {
    const res = await getCompareDetail(row.id)
    const data = res.data || {}
    Object.assign(detailData, {
      studentNameA: data.studentNameA || row.studentNameA,
      studentNameB: data.studentNameB || row.studentNameB,
      fileNameA: data.fileNameA || row.fileNameA,
      fileNameB: data.fileNameB || row.fileNameB,
      similarity: data.similarity || row.similarity,
      detectionType: data.detectType || data.detectionType || row.detectionType,
      detail: data.detail || '',
      contentA: data.contentA || '',
      contentB: data.contentB || ''
    })
  } catch (err) {
    ElMessage.error('获取详情失败')
  } finally {
    detailLoading.value = false
  }
}

/** 生成报告 */
async function handleGenerateReport(row) {
  row._reportLoading = true
  try {
    const res = await generateReport(row.id)
    ElMessage.success('报告生成成功')
    // 如果返回了下载路径，提示用户
    if (res.data?.reportPath) {
      ElMessage.info('可在检测报告页面查看和下载')
    }
    fetchTaskList()
  } catch (err) {
    ElMessage.error('生成报告失败')
  } finally {
    row._reportLoading = false
  }
}

// 页面挂载时加载数据
onMounted(() => {
  fetchTaskList()
  fetchAssignmentOptions()
})

onBeforeUnmount(() => {
  stopAutoRefresh()
})
</script>

<style lang="scss" scoped>
.similarity-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .similarity-text {
    min-width: 45px;
    text-align: right;
    font-weight: 600;
    color: #1B3A5C;
  }
}

.compare-content {
  .compare-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;
  }

  .compare-panels {
    display: flex;
    gap: 0;
    border: 1px solid #e4e7ed;
    border-radius: 6px;
    overflow: hidden;
  }

  .compare-panel {
    flex: 1;
    min-width: 0;
  }

  .panel-header {
    padding: 10px 14px;
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    border-bottom: 1px solid #e4e7ed;
  }

  .panel-header-a {
    background: #f0f5fa;
  }

  .panel-header-b {
    background: #faf5f0;
  }

  .panel-label {
    font-weight: 600;
    color: #1B3A5C;
    white-space: nowrap;
  }

  .panel-name {
    color: #303133;
    font-weight: 500;
  }

  .panel-file {
    color: #909399;
    font-size: 12px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .panel-body {
    padding: 12px 14px;
    font-size: 13px;
    line-height: 1.7;
    white-space: pre-wrap;
    word-break: break-all;
    max-height: 350px;
    overflow-y: auto;
    font-family: 'Consolas', 'Monaco', monospace;
    background: #fafbfc;
  }

  .compare-divider {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    width: 32px;
    flex-shrink: 0;
    background: #f5f7fa;
    border-left: 1px solid #e4e7ed;
    border-right: 1px solid #e4e7ed;
  }

  .divider-line {
    flex: 1;
    width: 1px;
    background: #dcdfe6;
  }

  .divider-icon {
    color: #909399;
    margin: 8px 0;
  }

  .compare-detail {
    margin-top: 16px;

    h4 {
      margin: 0 0 8px;
      color: #1B3A5C;
      font-size: 14px;
    }

    pre {
      background: #f5f7fa;
      border: 1px solid #e4e7ed;
      border-radius: 4px;
      padding: 12px;
      font-size: 13px;
      line-height: 1.6;
      white-space: pre-wrap;
      word-break: break-all;
      max-height: 200px;
      overflow-y: auto;
    }
  }
}

:deep(.highlight-line) {
  background: rgba(245, 108, 108, 0.12);
  border-left: 3px solid #f56c6c;
  padding-left: 6px;
  display: inline-block;
  width: 100%;
}

:deep(.no-content) {
  color: #c0c4cc;
  font-style: italic;
}
</style>
