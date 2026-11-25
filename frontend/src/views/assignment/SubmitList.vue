<template>
  <!-- 作业提交管理页面（教师/学生双角色） -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">{{ isTeacher ? '提交管理' : '我的提交' }}</h3>
    </div>

    <!-- 教师视图：显示作业标题 -->
    <div v-if="isTeacher && assignmentTitle" class="assignment-info">
      <el-icon><Notebook /></el-icon>
      <span>当前作业：<strong>{{ assignmentTitle }}</strong></span>
    </div>

    <!-- 教师视图表格 -->
    <el-table v-if="isTeacher" v-loading="loading" :data="submissionList" stripe border>
      <el-table-column prop="studentName" label="学生姓名" show-overflow-tooltip />
      <el-table-column prop="username" label="学号" show-overflow-tooltip />
      <el-table-column prop="fileName" label="文件名" show-overflow-tooltip />
      <el-table-column label="提交时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.submitTime || row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="分数" align="center" />
      <el-table-column label="操作" align="center" width="260">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button type="primary" link :icon="View" @click="handleViewFile(row)">查看文件</el-button>
            <el-button type="info" link :icon="Download" @click="handleDownloadFile(row)">下载</el-button>
            <el-button type="primary" link :icon="Edit" @click="handleGrade(row)">批改</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 学生视图表格 -->
    <el-table v-else v-loading="loading" :data="submissionList" stripe border>
      <el-table-column prop="assignmentTitle" label="作业标题" show-overflow-tooltip />
      <el-table-column prop="fileName" label="文件名" show-overflow-tooltip />
      <el-table-column label="提交时间" show-overflow-tooltip>
        <template #default="{ row }">
          {{ formatDateTime(row.submitTime || row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="分数" align="center" />
      <el-table-column prop="comment" label="评语" show-overflow-tooltip />
      <el-table-column label="操作" align="center" width="260">
        <template #default="{ row }">
          <div class="table-actions">
            <el-button type="primary" link :icon="View" @click="handleViewFile(row)">查看文件</el-button>
            <el-button type="info" link :icon="Download" @click="handleDownloadFile(row)">下载</el-button>
            <el-button type="primary" link :icon="Upload" @click="handleResubmit(row)">重新提交</el-button>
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

    <!-- 教师：批改对话框 -->
    <el-dialog
      v-model="gradeDialogVisible"
      title="批改作业"
      width="480px"
      destroy-on-close
    >
      <el-form :model="gradeForm" label-width="60px">
        <el-form-item label="学生">
          <span>{{ gradeForm.studentName }}</span>
        </el-form-item>
        <el-form-item label="分数">
          <el-input-number
            v-model="gradeForm.score"
            :min="0"
            :max="100"
            :step="1"
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="评语">
          <el-input
            v-model="gradeForm.comment"
            type="textarea"
            :rows="4"
            placeholder="请输入评语"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="gradeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="gradeLoading" @click="handleGradeSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 文件在线预览对话框 -->
    <el-dialog
      v-model="previewVisible"
      :title="`查看文件：${previewState.fileName}`"
      width="880px"
      top="5vh"
      destroy-on-close
    >
      <div v-loading="previewState.loading" class="file-preview-container">
        <template v-if="previewState.type === 'image'">
          <img :src="previewState.url" :alt="previewState.fileName" class="preview-image" />
        </template>
        <template v-else-if="previewState.type === 'pdf'">
          <iframe :src="previewState.url" class="preview-frame" frameborder="0"></iframe>
        </template>
        <template v-else-if="previewState.type === 'text'">
          <pre class="preview-text">{{ previewState.textContent }}</pre>
        </template>
        <template v-else-if="previewState.type === 'docx'">
          <div ref="docxContainerRef" class="preview-docx"></div>
        </template>
        <template v-else>
          <el-empty description="该类型文件暂不支持在线预览，请下载后查看">
            <el-button type="primary" :icon="Download" @click="handleDownloadFile({ filePath: previewState.filePath, fileName: previewState.fileName })">
              下载文件
            </el-button>
          </el-empty>
        </template>
      </div>
      <template #footer>
        <el-button :icon="Download" @click="handleDownloadFile({ filePath: previewState.filePath, fileName: previewState.fileName })">下载</el-button>
        <el-button type="primary" @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 学生：重新提交对话框 -->
    <el-dialog
      v-model="submitDialogVisible"
      title="重新提交作业"
      width="520px"
      destroy-on-close
    >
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
        <el-button type="primary" :loading="submitWorkLoading" :disabled="!uploadedFile.filePath" @click="handleConfirmResubmit">
          确认提交
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Edit, Upload, UploadFilled, Document, Notebook, Download } from '@element-plus/icons-vue'
import { getAssignmentSubmissions, getMySubmissions, submitAssignment } from '@/api/submission'
import { gradeSubmission } from '@/api/grade'
import { uploadFile, getFileUrl, getFilePreviewUrl, getPreviewType } from '@/api/file'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/dateFormat'

const route = useRoute()
const userStore = useUserStore()

// 角色判断：管理员和教师共享教师视图
const isTeacher = computed(() => {
  const roleId = userStore.userInfo?.roleId
  return roleId === 1 || roleId === 2
})

// 从路由获取作业信息
const assignmentId = computed(() => route.query.assignmentId)
const assignmentTitle = computed(() => route.query.title || '')

// 加载状态
const loading = ref(false)
const gradeLoading = ref(false)
const submitWorkLoading = ref(false)

// 列表数据
const submissionList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

// 批改表单
const gradeDialogVisible = ref(false)
const gradeForm = reactive({
  submissionId: null,
  studentName: '',
  score: 0,
  comment: ''
})

// 学生重新提交相关
const submitDialogVisible = ref(false)
const currentSubmission = reactive({ id: null, assignmentId: null, fileType: '' })
const uploadRef = ref(null)
const uploadProgress = ref(0)
const uploadedFile = reactive({ filePath: '', fileName: '', fileType: '' })

// 文件预览
const previewVisible = ref(false)
const docxContainerRef = ref(null)
const previewState = reactive({
  fileName: '',
  filePath: '',
  url: '',
  type: 'unsupported',
  textContent: '',
  loading: false
})

/** 状态标签颜色 */
function statusTag(status) {
  const map = { 0: 'info', 1: '', 2: 'success' }
  return map[status] || 'info'
}

/** 状态标签文字 */
function statusLabel(status) {
  const map = { 0: '待批改', 1: '已提交', 2: '已批改' }
  return map[status] || '未知'
}

/** 获取列表数据 */
async function fetchList() {
  loading.value = true
  try {
    let res
    if (isTeacher.value && assignmentId.value) {
      res = await getAssignmentSubmissions(assignmentId.value, queryParams)
    } else {
      res = await getMySubmissions(queryParams)
    }
    submissionList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取提交列表失败')
  } finally {
    loading.value = false
  }
}

/** 查看文件（在线预览） */
async function handleViewFile(row) {
  if (!row.filePath) {
    ElMessage.warning('暂无文件')
    return
  }
  previewState.fileName = row.fileName || ''
  previewState.filePath = row.filePath
  previewState.url = getFilePreviewUrl(row.filePath)
  previewState.type = getPreviewType(row.fileName)
  previewState.textContent = ''
  previewState.loading = false
  previewVisible.value = true

  // 文本类文件需要拉取内容
  if (previewState.type === 'text') {
    previewState.loading = true
    try {
      const resp = await fetch(previewState.url)
      if (!resp.ok) throw new Error('加载失败')
      previewState.textContent = await resp.text()
    } catch (e) {
      ElMessage.error('文件加载失败')
    } finally {
      previewState.loading = false
    }
  } else if (previewState.type === 'docx') {
    // docx 使用 docx-preview 在浏览器内渲染
    previewState.loading = true
    try {
      const resp = await fetch(previewState.url)
      if (!resp.ok) throw new Error('加载失败')
      const blob = await resp.blob()
      // 动态导入，避免影响首屏包体积
      const docx = await import('docx-preview')
      // 等待容器渲染到 DOM
      await nextTick()
      const container = docxContainerRef.value
      if (container) {
        container.innerHTML = ''
        await docx.renderAsync(blob, container, null, {
          className: 'docx-content',
          inWrapper: true,
          ignoreWidth: false,
          ignoreHeight: false,
          ignoreFonts: false,
          breakPages: true,
          experimental: true,
          useBase64URL: true
        })
      }
    } catch (e) {
      ElMessage.error('Word 文档预览失败，请下载后查看')
    } finally {
      previewState.loading = false
    }
  }
}

/** 下载文件 */
function handleDownloadFile(row) {
  if (!row.filePath) {
    ElMessage.warning('暂无文件')
    return
  }
  window.open(getFileUrl(row.filePath), '_blank')
}

/** 打开批改对话框 */
function handleGrade(row) {
  gradeForm.submissionId = row.id
  gradeForm.studentName = row.studentName
  gradeForm.score = row.score || 0
  gradeForm.comment = row.comment || ''
  gradeDialogVisible.value = true
}

/** 提交批改 */
async function handleGradeSubmit() {
  gradeLoading.value = true
  try {
    await gradeSubmission({
      submissionId: gradeForm.submissionId,
      score: gradeForm.score,
      comment: gradeForm.comment
    })
    ElMessage.success('批改成功')
    gradeDialogVisible.value = false
    fetchList()
  } catch (err) {
    ElMessage.error('批改失败')
  } finally {
    gradeLoading.value = false
  }
}

/** 学生：打开重新提交对话框 */
function handleResubmit(row) {
  currentSubmission.id = row.id
  currentSubmission.assignmentId = row.assignmentId
  currentSubmission.fileType = row.fileType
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
    uploadedFile.fileType = currentSubmission.fileType
    ElMessage.success('文件上传成功')
  } catch (err) {
    uploadProgress.value = 0
    ElMessage.error('文件上传失败')
  }
}

/** 确认重新提交 */
async function handleConfirmResubmit() {
  submitWorkLoading.value = true
  try {
    await submitAssignment({
      assignmentId: currentSubmission.assignmentId,
      filePath: uploadedFile.filePath,
      fileName: uploadedFile.fileName,
      fileType: uploadedFile.fileType
    })
    ElMessage.success('重新提交成功')
    submitDialogVisible.value = false
    fetchList()
  } catch (err) {
    ElMessage.error('重新提交失败')
  } finally {
    submitWorkLoading.value = false
  }
}

// 页面挂载时加载数据
onMounted(() => {
  fetchList()
})
</script>

<style lang="scss" scoped>
.assignment-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #f0f5fa;
  border-radius: 6px;
  border: 1px solid #d6e4f0;
  color: #1B3A5C;
  font-size: 14px;
}

.file-preview-container {
  min-height: 480px;
  max-height: 70vh;
  overflow: auto;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  background: #fafafa;
  border-radius: 6px;
  padding: 12px;

  .preview-image {
    max-width: 100%;
    max-height: 70vh;
    object-fit: contain;
  }

  .preview-frame {
    width: 100%;
    height: 70vh;
    border: none;
    background: #fff;
  }

  .preview-text {
    width: 100%;
    margin: 0;
    padding: 12px;
    background: #1e1e1e;
    color: #dcdcdc;
    border-radius: 4px;
    white-space: pre-wrap;
    word-break: break-all;
    font-family: 'Consolas', 'Monaco', monospace;
    font-size: 13px;
    line-height: 1.6;
    max-height: 70vh;
    overflow: auto;
  }

  .preview-docx {
    width: 100%;
    background: #fff;
    padding: 0;

    :deep(.docx-wrapper) {
      background: #f5f5f5;
      padding: 16px 0;
    }

    :deep(.docx-wrapper > section.docx) {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      margin-bottom: 16px;
      background: #fff;
    }
  }
}
</style>
