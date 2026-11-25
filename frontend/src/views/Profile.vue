<template>
  <!-- 个人信息页面 -->
  <div class="page-container profile-page">
    <div class="page-header">
      <h3 class="page-title">个人中心</h3>
    </div>

    <el-tabs v-model="activeTab" type="border-card">
      <!-- 基本信息标签页 -->
      <el-tab-pane label="基本信息" name="basic">
        <el-form
          ref="basicFormRef"
          :model="basicForm"
          :rules="basicRules"
          label-width="80px"
          style="max-width: 500px; margin: 20px auto"
        >
          <el-form-item label="用户名">
            <el-input :value="userStore.userInfo?.username" disabled />
          </el-form-item>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="basicForm.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="basicForm.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="basicForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="basicLoading" @click="handleBasicSubmit">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 修改密码标签页 -->
      <el-tab-pane label="修改密码" name="password">
        <el-form
          ref="pwdFormRef"
          :model="pwdForm"
          :rules="pwdRules"
          label-width="100px"
          style="max-width: 500px; margin: 20px auto"
        >
          <el-form-item label="当前密码" prop="oldPassword">
            <el-input v-model="pwdForm.oldPassword" type="password" placeholder="请输入当前密码" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="pwdForm.newPassword" type="password" placeholder="请输入新密码" show-password />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="pwdForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="pwdLoading" @click="handlePwdSubmit">修改密码</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 头像设置标签页 -->
      <el-tab-pane label="头像设置" name="avatar">
        <div class="avatar-section">
          <!-- 当前头像展示 -->
          <div class="current-avatar">
            <el-avatar :size="120" :src="currentAvatarUrl" class="avatar-display">
              <el-icon :size="48"><UserFilled /></el-icon>
            </el-avatar>
            <p class="avatar-tip">当前头像</p>
          </div>

          <!-- 头像上传 -->
          <div class="avatar-upload">
            <el-upload
              ref="uploadRef"
              class="avatar-uploader"
              accept="image/*"
              :show-file-list="false"
              :http-request="handleAvatarUpload"
              :before-upload="beforeAvatarUpload"
            >
              <div class="upload-trigger">
                <img v-if="previewUrl" :src="previewUrl" class="preview-image" />
                <div v-else class="upload-placeholder">
                  <el-icon :size="32"><Plus /></el-icon>
                  <span>点击选择图片</span>
                </div>
              </div>
            </el-upload>
            <p class="upload-tip">支持 JPG、PNG 格式，文件大小不超过 2MB</p>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled, Plus } from '@element-plus/icons-vue'
import { updateProfile, updatePassword, uploadAvatar } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('basic')

// ===== 基本信息 =====
const basicFormRef = ref(null)
const basicLoading = ref(false)

const basicForm = reactive({
  realName: '',
  phone: '',
  email: ''
})

const basicRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

/** 初始化基本信息表单 */
function initBasicForm() {
  const info = userStore.userInfo
  if (info) {
    basicForm.realName = info.realName || ''
    basicForm.phone = info.phone || ''
    basicForm.email = info.email || ''
  }
}

/** 保存基本信息 */
async function handleBasicSubmit() {
  if (!basicFormRef.value) return
  await basicFormRef.value.validate()
  basicLoading.value = true
  try {
    await updateProfile(basicForm)
    // 同步更新 store 中的用户信息
    const updatedInfo = { ...userStore.userInfo, ...basicForm }
    userStore.setUserInfo(updatedInfo)
    ElMessage.success('个人信息更新成功')
  } catch (err) {
    ElMessage.error('更新个人信息失败')
  } finally {
    basicLoading.value = false
  }
}

// ===== 修改密码 =====
const pwdFormRef = ref(null)
const pwdLoading = ref(false)

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验器 */
const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

/** 修改密码 */
async function handlePwdSubmit() {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate()
  pwdLoading.value = true
  try {
    await updatePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    // 清空表单
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } catch (err) {
    ElMessage.error('密码修改失败')
  } finally {
    pwdLoading.value = false
  }
}

// ===== 头像设置 =====
const uploadRef = ref(null)
const previewUrl = ref('')

/** 当前头像完整地址 */
const currentAvatarUrl = computed(() => {
  const avatar = userStore.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/download/${avatar}`
})

/** 上传前校验 */
function beforeAvatarUpload(file) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }

  // 生成本地预览
  previewUrl.value = URL.createObjectURL(file)
  return true
}

/** 自定义头像上传逻辑 */
async function handleAvatarUpload(options) {
  const formData = new FormData()
  formData.append('file', options.file)

  try {
    const res = await uploadAvatar(formData)
    const filePath = res.data?.filePath || res.data?.path || res.data

    userStore.updateAvatar(filePath)

    ElMessage.success('头像更新成功')
  } catch (err) {
    ElMessage.error('头像上传失败')
    previewUrl.value = ''
  }
}

// 页面挂载时初始化表单
onMounted(() => {
  initBasicForm()
})
</script>

<style lang="scss" scoped>
.profile-page {
  :deep(.el-tabs__content) {
    padding: 20px;
  }

  :deep(.el-tabs--border-card) {
    border-color: #dcdfe6;
    box-shadow: none;
  }
}

/* 头像设置区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
  gap: 30px;
}

.current-avatar {
  text-align: center;

  .avatar-display {
    background: #4a90d9;
    border: 3px solid #e8eef5;
    box-shadow: 0 2px 12px rgba(27, 58, 92, 0.15);
  }

  .avatar-tip {
    margin-top: 10px;
    color: #8c939d;
    font-size: 13px;
  }
}

.avatar-upload {
  text-align: center;

  .upload-trigger {
    width: 150px;
    height: 150px;
    border: 2px dashed #dcdfe6;
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: border-color 0.2s;
    overflow: hidden;

    &:hover {
      border-color: #4a90d9;
    }
  }

  .preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .upload-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    color: #8c939d;

    span {
      font-size: 13px;
    }
  }

  .upload-tip {
    margin-top: 10px;
    color: #8c939d;
    font-size: 12px;
  }
}
</style>
