<template>
  <!-- 成绩列表页面（教师/学生双角色） -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">成绩列表</h3>
      <el-button v-if="isTeacher" type="primary" :icon="Download" @click="handleExport">导出成绩</el-button>
    </div>

    <!-- 教师视图：筛选区域 -->
    <div v-if="isTeacher" class="search-bar">
      <el-select
        v-model="queryParams.assignmentId"
        placeholder="请选择作业"
        clearable
        style="min-width: 200px"
        @change="handleSearch"
      >
        <el-option
          v-for="item in assignmentOptions"
          :key="item.id"
          :label="item.title"
          :value="item.id"
        />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 教师视图表格 -->
    <el-table v-if="isTeacher" v-loading="loading" :data="gradeList" stripe border>
      <el-table-column prop="studentName" label="学生姓名" show-overflow-tooltip />
      <el-table-column prop="username" label="学号" show-overflow-tooltip />
      <el-table-column prop="assignmentTitle" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="score" label="分数" align="center" />
      <el-table-column prop="comment" label="评语" show-overflow-tooltip />
      <el-table-column label="批改时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.gradeTime || row.updateTime) }}
        </template>
      </el-table-column>
    </el-table>

    <!-- 学生视图表格 -->
    <el-table v-else v-loading="loading" :data="gradeList" stripe border>
      <el-table-column prop="assignmentTitle" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="score" label="分数" align="center" />
      <el-table-column prop="comment" label="评语" show-overflow-tooltip />
      <el-table-column label="批改时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.gradeTime || row.updateTime) }}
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
      @size-change="fetchList"
      @current-change="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import { getGradeList, getMyGrades, exportGrades } from '@/api/grade'
import { getAllAssignments, getAssignmentList } from '@/api/assignment'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/dateFormat'

const userStore = useUserStore()

// 角色判断：管理员和教师共享教师视图
const isTeacher = computed(() => {
  const roleId = userStore.userInfo?.roleId
  return roleId === 1 || roleId === 2
})

// 加载状态
const loading = ref(false)

// 列表数据
const gradeList = ref([])
const total = ref(0)

// 作业选项（教师筛选用）
const assignmentOptions = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  assignmentId: ''
})

/** 获取成绩列表 */
async function fetchList() {
  loading.value = true
  try {
    let res
    if (isTeacher.value && queryParams.assignmentId) {
      res = await getGradeList(queryParams.assignmentId, queryParams)
    } else if (isTeacher.value) {
      gradeList.value = []
      total.value = 0
      loading.value = false
      return
    } else {
      res = await getMyGrades(queryParams)
    }
    gradeList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取成绩列表失败')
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
  fetchList()
}

/** 重置 */
function handleReset() {
  queryParams.assignmentId = ''
  queryParams.pageNum = 1
  fetchList()
}

/** 导出成绩 */
async function handleExport() {
  if (!queryParams.assignmentId) {
    ElMessage.warning('请先选择作业')
    return
  }
  try {
    const res = await exportGrades(queryParams.assignmentId)
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '成绩导出.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (err) {
    ElMessage.error('导出失败')
  }
}

// 页面挂载时加载数据
onMounted(() => {
  fetchList()
  if (isTeacher.value) {
    fetchAssignmentOptions()
  }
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
