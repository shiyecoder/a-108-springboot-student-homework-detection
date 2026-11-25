<template>
  <!-- 教师课程管理页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">课程管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">创建课程</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.courseName"
        placeholder="请输入课程名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 课程列表表格 -->
    <el-table v-loading="loading" :data="courseList" stripe border>
      <el-table-column prop="courseName" label="课程名称" show-overflow-tooltip />
      <el-table-column prop="courseCode" label="课程编号" show-overflow-tooltip />
      <el-table-column prop="semester" label="学期" show-overflow-tooltip />
      <el-table-column prop="studentCount" label="学生人数" align="center" />
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '进行中' : '已结束' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
            <el-button type="primary" link :icon="User" @click="handleViewStudents(row)">查看学生</el-button>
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
      @size-change="fetchCourseList"
      @current-change="fetchCourseList"
    />

    <!-- 创建/编辑课程对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑课程' : '创建课程'"
      width="520px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="formData.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入课程描述"
          />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="formData.semester" placeholder="请输入学期，如：2025-2026第一学期" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 查看学生对话框 -->
    <el-dialog
      v-model="studentDialogVisible"
      :title="`${currentCourse.courseName} - 学生列表`"
      width="650px"
      destroy-on-close
    >
      <el-table v-loading="studentLoading" :data="studentList" stripe border>
        <el-table-column prop="studentName" label="学生姓名" show-overflow-tooltip />
        <el-table-column prop="username" label="学号" show-overflow-tooltip />
        <el-table-column label="加入时间" show-overflow-tooltip>
          <template #default="{ row }">
            {{ formatDateTime(row.joinTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center">
          <template #default="{ row }">
            <el-button type="danger" link :icon="Delete" @click="handleRemoveStudent(row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, User } from '@element-plus/icons-vue'
import { getCourseList, getAllCourses, addCourse, updateCourse, deleteCourse, getCourseStudents, removeStudent } from '@/api/course'
import { formatDateTime } from '@/utils/dateFormat'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const isAdmin = userStore.userInfo?.roleId === 1

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)
const studentLoading = ref(false)

// 课程列表数据
const courseList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  courseName: ''
})

// 对话框状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  courseName: '',
  description: '',
  semester: ''
})

// 表单验证规则
const formRules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }]
}

// 学生列表相关
const studentDialogVisible = ref(false)
const studentList = ref([])
const currentCourse = reactive({ id: null, courseName: '' })

/** 获取课程列表 */
async function fetchCourseList() {
  loading.value = true
  try {
    let res
    if (isAdmin) {
      res = await getCourseList(queryParams)
    } else {
      res = await getAllCourses(queryParams)
    }
    courseList.value = res.data?.records || res.data?.list || res.data || []
    total.value = res.data?.total || courseList.value.length
  } catch (err) {
    ElMessage.error('获取课程列表失败')
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  fetchCourseList()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.courseName = ''
  queryParams.pageNum = 1
  fetchCourseList()
}

/** 重置表单数据 */
function resetForm() {
  formData.id = null
  formData.courseName = ''
  formData.description = ''
  formData.semester = ''
}

/** 创建课程 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑课程 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    courseName: row.courseName,
    description: row.description,
    semester: row.semester
  })
  dialogVisible.value = true
}

/** 提交表单（创建/编辑） */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateCourse(formData)
      ElMessage.success('更新课程成功')
    } else {
      await addCourse(formData)
      ElMessage.success('创建课程成功')
    }
    dialogVisible.value = false
    fetchCourseList()
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新课程失败' : '创建课程失败')
  } finally {
    submitLoading.value = false
  }
}

/** 删除课程 */
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除课程「${row.courseName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCourse(row.id)
      ElMessage.success('删除课程成功')
      fetchCourseList()
    } catch (err) {
      ElMessage.error('删除课程失败')
    }
  }).catch(() => {})
}

/** 查看课程学生 */
async function handleViewStudents(row) {
  currentCourse.id = row.id
  currentCourse.courseName = row.courseName
  studentDialogVisible.value = true
  studentLoading.value = true
  try {
    const res = await getCourseStudents(row.id)
    studentList.value = res.data || []
  } catch (err) {
    ElMessage.error('获取学生列表失败')
  } finally {
    studentLoading.value = false
  }
}

/** 移除学生 */
function handleRemoveStudent(row) {
  ElMessageBox.confirm(`确定要将学生「${row.studentName}」从课程中移除吗？`, '移除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await removeStudent(currentCourse.id, row.studentId)
      ElMessage.success('移除学生成功')
      // 刷新学生列表
      const res = await getCourseStudents(currentCourse.id)
      studentList.value = res.data || []
      fetchCourseList()
    } catch (err) {
      ElMessage.error('移除学生失败')
    }
  }).catch(() => {})
}

// 页面挂载时加载数据
onMounted(() => {
  fetchCourseList()
})
</script>

<style lang="scss" scoped>
.page-container {
  .search-bar {
    .el-input,
    .el-select {
      :deep(.el-input__wrapper) {
        transition: box-shadow 0.2s;
      }
    }
  }
}
</style>
