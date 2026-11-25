<template>
  <!-- 学生我的课程页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">我的课程</h3>
    </div>

    <!-- 加入课程区域 -->
    <div class="join-section">
      <el-input
        v-model="courseCode"
        placeholder="请输入课程编号"
        clearable
        style="width: 260px"
        @keyup.enter="handleJoinCourse"
      />
      <el-button type="primary" :icon="CirclePlus" :loading="joinLoading" @click="handleJoinCourse">
        加入课程
      </el-button>
    </div>

    <!-- 我的课程列表 -->
    <el-table v-loading="loading" :data="courseList" stripe border>
      <el-table-column prop="courseName" label="课程名称" show-overflow-tooltip />
      <el-table-column prop="courseCode" label="课程编号" show-overflow-tooltip />
      <el-table-column prop="semester" label="学期" show-overflow-tooltip />
      <el-table-column prop="teacherName" label="教师姓名" show-overflow-tooltip />
      <el-table-column label="加入时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.joinTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template #default="{ row }">
          <el-button type="primary" link :icon="Notebook" @click="handleViewAssignments(row)">查看作业</el-button>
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
      @size-change="fetchMyCourses"
      @current-change="fetchMyCourses"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CirclePlus, Notebook } from '@element-plus/icons-vue'
import { getMyCourses, joinCourse } from '@/api/course'
import { formatDateTime } from '@/utils/dateFormat'

const router = useRouter()

// 加载状态
const loading = ref(false)
const joinLoading = ref(false)

// 课程列表数据
const courseList = ref([])
const total = ref(0)

// 加入课程的编号
const courseCode = ref('')

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

/** 获取我的课程列表 */
async function fetchMyCourses() {
  loading.value = true
  try {
    const res = await getMyCourses(queryParams)
    courseList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

/** 加入课程 */
async function handleJoinCourse() {
  if (!courseCode.value.trim()) {
    ElMessage.warning('请输入课程编号')
    return
  }
  joinLoading.value = true
  try {
    await joinCourse(courseCode.value.trim())
    ElMessage.success('加入课程成功')
    courseCode.value = ''
    fetchMyCourses()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || '加入课程失败')
  } finally {
    joinLoading.value = false
  }
}

/** 查看作业 - 跳转到作业列表并携带课程ID筛选 */
function handleViewAssignments(row) {
  router.push({ path: '/assignment/list', query: { courseId: row.courseId || row.id } })
}

// 页面挂载时加载数据
onMounted(() => {
  fetchMyCourses()
})
</script>

<style lang="scss" scoped>
.join-section {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 16px;
  background: #f0f5fa;
  border-radius: 6px;
  border: 1px solid #d6e4f0;
}
</style>
