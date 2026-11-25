<template>
  <!-- 作业列表页面（教师/学生双角色） -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">作业列表</h3>
      <el-button v-if="isTeacher || isAdmin" type="primary" :icon="Plus" @click="handleAdd">发布作业</el-button>
    </div>

    <!-- 管理员/教师搜索栏 -->
    <div v-if="isTeacher || isAdmin" class="search-bar">
      <el-input
        v-model="queryParams.title"
        placeholder="请输入作业标题"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 管理员/教师视图表格 -->
    <el-table v-if="isTeacher || isAdmin" v-loading="loading" :data="assignmentList" stripe border>
      <el-table-column prop="title" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="courseName" label="所属课程" show-overflow-tooltip />
      <el-table-column label="文件类型" align="center">
        <template #default="{ row }">
          <el-tag :type="fileTypeTag(row.fileType)">{{ fileTypeLabel(row.fileType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="截止时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.deadline) }}
        </template>
      </el-table-column>
      <el-table-column label="提交情况" align="center">
        <template #default="{ row }">
          <span>{{ row.submitCount || 0 }} / {{ row.totalCount || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="360">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button type="primary" link :icon="Tickets" @click="handleViewDetail(row)">详情</el-button>
            <el-button type="primary" link :icon="View" @click="handleViewSubmissions(row)">查看提交</el-button>
            <el-button type="primary" link :icon="Download" @click="handleBatchDownload(row)">下载</el-button>
            <el-button type="primary" link :icon="Edit" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 学生视图表格 -->
    <el-table v-else v-loading="loading" :data="assignmentList" stripe border>
      <el-table-column prop="title" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="courseName" label="所属课程" show-overflow-tooltip />
      <el-table-column label="文件类型" align="center">
        <template #default="{ row }">
          <el-tag :type="fileTypeTag(row.fileType)">{{ fileTypeLabel(row.fileType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="截止时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.deadline) }}
        </template>
      </el-table-column>
      <el-table-column label="提交状态" align="center">
        <template #default="{ row }">
          <el-tag :type="submitStatusTag(row.submitStatus)">{{ submitStatusLabel(row.submitStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="260">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button type="primary" link :icon="Tickets" @click="handleViewDetail(row)">详情</el-button>
            <el-button
              v-if="row.submitStatus !== 2"
              type="primary"
              link
              :icon="Upload"
              @click="handleSubmitWork(row)"
            >{{ row.submitStatus === 1 ? '重新提交' : '提交作业' }}</el-button>
            <span v-else style="color: #909399; font-size: 13px;">已批改，不可修改</span>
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
      @size-change="fetchList"
      @current-change="fetchList"
    />

    <!-- 教师：创建/编辑作业对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditMode ? '编辑作业' : '发布作业'"
      width="560px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入作业标题" />
        </el-form-item>
        <el-form-item label="作业描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入作业描述"
          />
        </el-form-item>
        <el-form-item label="所属课程" prop="courseId">
          <el-select
            v-model="formData.courseId"
            placeholder="请选择课程"
            style="min-width: 200px; width: 100%"
          >
            <el-option
              v-for="course in teacherCourses"
              :key="course.id"
              :label="course.courseName"
              :value="course.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="文件类型" prop="fileType">
          <el-select
            v-model="formData.fileType"
            placeholder="请选择文件类型"
            style="min-width: 200px; width: 100%"
          >
            <el-option label="文档" value="document" />
            <el-option label="代码" value="code" />
            <el-option label="图片" value="image" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker
            v-model="formData.deadline"
            type="datetime"
            placeholder="请选择截止时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleFormSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 作业详情对话框（教师/学生/管理员通用） -->
    <el-dialog
      v-model="detailVisible"
      title="作业详情"
      width="640px"
      destroy-on-close
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="作业标题">{{ detailData.title }}</el-descriptions-item>
        <el-descriptions-item label="所属课程">{{ detailData.courseName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="文件类型">
          <el-tag :type="fileTypeTag(detailData.fileType)">{{ fileTypeLabel(detailData.fileType) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="截止时间">{{ formatDateTime(detailData.deadline) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.submitStatus !== undefined && detailData.submitStatus !== null" label="提交状态">
          <el-tag :type="submitStatusTag(detailData.submitStatus)">{{ submitStatusLabel(detailData.submitStatus) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="作业描述">
          <div class="assignment-description">{{ detailData.description || '（暂无描述）' }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button type="primary" @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 学生：提交作业对话框 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="提交作业"
      width="520px"
      destroy-on-close
    >
      <div style="margin-bottom: 12px; color: #606266;">
        作业：<strong>{{ currentAssignment.title }}</strong>
      </div>
      <el-upload
        ref="uploadRef"
        :http-request="handleUpload"
        :limit="1"
        :on-exceed="handleExceed"
        :before-upload="beforeUpload"
        drag
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
      </el-upload>
      <div v-if="uploadProgress > 0 && uploadProgress < 100" style="margin-top: 12px;">
        <el-progress :percentage="uploadProgress" />
      </div>
      <div v-if="uploadedFile.filePath" style="margin-top: 12px; color: #1B3A5C;">
        <el-icon><Document /></el-icon> 已上传：{{ uploadedFile.fileName }}
      </div>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitWorkLoading" :disabled="!uploadedFile.filePath" @click="handleConfirmSubmit">
          确认提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, View, Upload, UploadFilled, Document, Download, Tickets } from '@element-plus/icons-vue'
import { getAllAssignments, getAssignmentList, getMyAssignments, addAssignment, updateAssignment, deleteAssignment } from '@/api/assignment'
import { getCourseList, getAllCourses } from '@/api/course'
import { submitAssignment, batchDownloadSubmissions } from '@/api/submission'
import { uploadFile } from '@/api/file'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/dateFormat'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 角色判断：roleId 1=管理员, 2=教师, 3=学生
const isAdmin = computed(() => userStore.userInfo?.roleId === 1)
const isTeacher = computed(() => userStore.userInfo?.roleId === 2)
const isStudent = computed(() => userStore.userInfo?.roleId === 3)

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)
const submitWorkLoading = ref(false)

// 列表数据
const assignmentList = ref([])
const total = ref(0)

// 教师课程列表（用于下拉选择）
const teacherCourses = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
  courseId: ''
})

// 对话框状态
const dialogVisible = ref(false)
const isEditMode = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  title: '',
  description: '',
  courseId: '',
  fileType: '',
  deadline: ''
})

// 表单验证规则
const formRules = {
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  fileType: [{ required: true, message: '请选择文件类型', trigger: 'change' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

// 学生提交作业相关
const submitDialogVisible = ref(false)
const currentAssignment = reactive({ id: null, title: '', fileType: '' })
const uploadRef = ref(null)
const uploadProgress = ref(0)
const uploadedFile = reactive({ filePath: '', fileName: '', fileType: '' })

// 作业详情对话框
const detailVisible = ref(false)
const detailData = reactive({
  id: null,
  title: '',
  description: '',
  courseName: '',
  fileType: '',
  deadline: '',
  createTime: '',
  submitStatus: null
})

/** 查看作业详情 */
function handleViewDetail(row) {
  Object.assign(detailData, {
    id: row.id,
    title: row.title,
    description: row.description,
    courseName: row.courseName,
    fileType: row.fileType,
    deadline: row.deadline,
    createTime: row.createTime,
    submitStatus: row.submitStatus
  })
  detailVisible.value = true
}

/** 文件类型标签颜色 */
function fileTypeTag(type) {
  const map = { document: '', code: 'success', image: 'info' }
  return map[type] || 'info'
}

/** 文件类型标签文字 */
function fileTypeLabel(type) {
  const map = { document: '文档', code: '代码', image: '图片' }
  return map[type] || type
}

/** 提交状态标签颜色 */
function submitStatusTag(status) {
  const map = { 0: 'info', 1: 'success', 2: '' }
  return map[status] || 'info'
}

/** 提交状态标签文字 */
function submitStatusLabel(status) {
  const map = { 0: '未提交', 1: '已提交', 2: '已批改' }
  return map[status] || '未提交'
}

/** 获取列表数据 */
async function fetchList() {
  loading.value = true
  try {
    let res
    if (isAdmin.value) {
      res = await getAllAssignments(queryParams)
    } else if (isTeacher.value) {
      res = await getAssignmentList(queryParams)
    } else {
      res = await getMyAssignments(queryParams)
    }
    assignmentList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取作业列表失败')
  } finally {
    loading.value = false
  }
}

/** 获取课程列表（管理员获取全部，教师获取自己的） */
async function fetchTeacherCourses() {
  try {
    const api = isAdmin.value ? getCourseList : getAllCourses
    const res = await api({ pageNum: 1, pageSize: 999 })
    teacherCourses.value = res.data?.list || res.data || []
  } catch (err) {
    ElMessage.error('获取课程列表失败')
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  fetchList()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.title = ''
  queryParams.pageNum = 1
  fetchList()
}

/** 重置表单 */
function resetForm() {
  formData.id = null
  formData.title = ''
  formData.description = ''
  formData.courseId = ''
  formData.fileType = ''
  formData.deadline = ''
}

/** 发布作业 */
function handleAdd() {
  resetForm()
  isEditMode.value = false
  dialogVisible.value = true
}

/** 编辑作业 */
function handleEdit(row) {
  resetForm()
  isEditMode.value = true
  Object.assign(formData, {
    id: row.id,
    title: row.title,
    description: row.description,
    courseId: row.courseId,
    fileType: row.fileType,
    deadline: row.deadline
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleFormSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEditMode.value) {
      await updateAssignment(formData)
      ElMessage.success('更新作业成功')
    } else {
      await addAssignment(formData)
      ElMessage.success('发布作业成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch (err) {
    ElMessage.error(isEditMode.value ? '更新作业失败' : '发布作业失败')
  } finally {
    submitLoading.value = false
  }
}

/** 删除作业 */
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除作业「${row.title}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAssignment(row.id)
      ElMessage.success('删除作业成功')
      fetchList()
    } catch (err) {
      ElMessage.error('删除作业失败')
    }
  }).catch(() => {})
}

/** 批量下载提交文件 */
async function handleBatchDownload(row) {
  try {
    const res = await batchDownloadSubmissions(row.id)
    const blob = new Blob([res.data], { type: 'application/zip' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const disposition = res.headers['content-disposition']
    let fileName = `作业提交文件_${row.title || row.id}.zip`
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
    ElMessage.error('下载失败')
  }
}

/** 查看提交 - 跳转到提交列表 */
function handleViewSubmissions(row) {
  router.push({ path: '/assignment/submit', query: { assignmentId: row.id, title: row.title } })
}

/** 学生：打开提交作业对话框 */
function handleSubmitWork(row) {
  currentAssignment.id = row.id
  currentAssignment.title = row.title
  currentAssignment.fileType = row.fileType
  uploadedFile.filePath = ''
  uploadedFile.fileName = ''
  uploadedFile.fileType = ''
  uploadProgress.value = 0
  submitDialogVisible.value = true
}

/** 上传前校验 */
function beforeUpload(file) {
  const maxSize = 50 * 1024 * 1024
  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过50MB')
    return false
  }
  return true
}

/** 超出文件数量限制 */
function handleExceed() {
  ElMessage.warning('只能上传一个文件，请先删除已上传的文件')
}

/** 自定义上传 */
async function handleUpload(options) {
  const formDataObj = new FormData()
  formDataObj.append('file', options.file)
  uploadProgress.value = 10
  try {
    const res = await uploadFile(formDataObj)
    uploadProgress.value = 100
    uploadedFile.filePath = typeof res.data === 'string' ? res.data : (res.data?.filePath || res.data?.path || '')
    uploadedFile.fileName = options.file.name
    uploadedFile.fileType = currentAssignment.fileType
    ElMessage.success('文件上传成功')
  } catch (err) {
    uploadProgress.value = 0
    ElMessage.error('文件上传失败')
  }
}

/** 确认提交作业 */
async function handleConfirmSubmit() {
  submitWorkLoading.value = true
  try {
    await submitAssignment({
      assignmentId: currentAssignment.id,
      filePath: uploadedFile.filePath,
      fileName: uploadedFile.fileName,
      fileType: uploadedFile.fileType
    })
    ElMessage.success('作业提交成功')
    submitDialogVisible.value = false
    fetchList()
  } catch (err) {
    ElMessage.error('作业提交失败')
  } finally {
    submitWorkLoading.value = false
  }
}

// 页面挂载时加载数据
onMounted(() => {
  // 如果URL携带courseId参数，设置为筛选条件
  if (route.query.courseId) {
    queryParams.courseId = route.query.courseId
  }
  fetchList()
  if (isTeacher.value || isAdmin.value) {
    fetchTeacherCourses()
  }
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

.assignment-description {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.6;
  color: #303133;
  min-height: 24px;
}
</style>
