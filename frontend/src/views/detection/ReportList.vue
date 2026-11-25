<template>
  <!-- 检测报告列表页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">检测报告</h3>
    </div>

    <!-- 报告列表表格 -->
    <el-table v-loading="loading" :data="reportList" stripe border>
      <el-table-column prop="assignmentTitle" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="reportPath" label="报告路径" show-overflow-tooltip />
      <el-table-column label="创建时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template #default="{ row }">
          <el-button type="primary" link :icon="Download" @click="handleDownload(row)">下载</el-button>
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
      @size-change="fetchReportList"
      @current-change="fetchReportList"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import { getReportList, downloadReport } from '@/api/detection'
import { formatDateTime } from '@/utils/dateFormat'

// 加载状态
const loading = ref(false)

// 报告列表数据
const reportList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

/** 获取报告列表 */
async function fetchReportList() {
  loading.value = true
  try {
    const res = await getReportList(queryParams)
    reportList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取报告列表失败')
  } finally {
    loading.value = false
  }
}

/** 下载报告 */
async function handleDownload(row) {
  if (!row.taskId) {
    ElMessage.warning('报告文件不存在')
    return
  }
  try {
    const res = await downloadReport(row.taskId)
    const blob = new Blob([res.data], { type: 'application/octet-stream' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const disposition = res.headers['content-disposition']
    let fileName = `检测报告_${row.assignmentTitle || row.taskId}.pdf`
    if (disposition) {
      const match = disposition.match(/filename=(.+)/)
      if (match) fileName = decodeURIComponent(match[1])
    }
    link.download = fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  } catch (err) {
    ElMessage.error('下载报告失败')
  }
}

// 页面挂载时加载数据
onMounted(() => {
  fetchReportList()
})
</script>

<style lang="scss" scoped>
.page-container {
  .search-bar {
    .el-select {
      :deep(.el-input__wrapper) {
        transition: box-shadow 0.2s;
      }
    }
  }
}
</style>
