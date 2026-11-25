<template>
  <!-- 用户管理页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">用户管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增用户</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.username"
        placeholder="请输入用户名"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-input
        v-model="queryParams.realName"
        placeholder="请输入真实姓名"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select
        v-model="queryParams.roleId"
        placeholder="请选择角色"
        clearable
        style="min-width: 200px"
      >
        <el-option
          v-for="role in roleList"
          :key="role.id"
          :label="role.roleName"
          :value="role.id"
        />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 用户列表表格 -->
    <el-table v-loading="loading" :data="userList" stripe border>
      <el-table-column prop="username" label="用户名" show-overflow-tooltip />
      <el-table-column prop="realName" label="真实姓名" show-overflow-tooltip />
      <el-table-column label="头像" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.avatar"
            :src="getAvatarUrl(row.avatar)"
            :preview-src-list="[getAvatarUrl(row.avatar)]"
            preview-teleported
            fit="cover"
            style="width: 40px; height: 40px; border-radius: 50%"
          />
          <el-avatar v-else :size="40" :icon="UserFilled" />
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" show-overflow-tooltip />
      <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
      <el-table-column label="角色" align="center">
        <template #default="{ row }">
          <el-tag type="primary">{{ row.roleName || '未分配' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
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
      @size-change="fetchUserList"
      @current-change="fetchUserList"
    />

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="520px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item v-if="!isEdit" label="密码" prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="formData.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="formData.status"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, UserFilled } from '@element-plus/icons-vue'
import { getUserList, addUser, updateUser, deleteUser } from '@/api/user'
import { getAllRoles } from '@/api/role'
import { formatDateTime } from '@/utils/dateFormat'

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 用户列表数据
const userList = ref([])
const total = ref(0)

// 角色列表（用于下拉选择）
const roleList = ref([])

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  realName: '',
  roleId: ''
})

// 对话框状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleId: '',
  status: 1
})

// 表单验证规则
const formRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

/** 构建头像完整地址 */
function getAvatarUrl(avatar) {
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/download/${avatar}`
}

/** 获取用户列表 */
async function fetchUserList() {
  loading.value = true
  try {
    const res = await getUserList(queryParams)
    userList.value = res.data?.records || res.data?.list || []
    total.value = res.data?.total || 0
  } catch (err) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

/** 获取角色列表 */
async function fetchRoleList() {
  try {
    const res = await getAllRoles()
    roleList.value = res.data || []
  } catch (err) {
    ElMessage.error('获取角色列表失败')
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  fetchUserList()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.username = ''
  queryParams.realName = ''
  queryParams.roleId = ''
  queryParams.pageNum = 1
  fetchUserList()
}

/** 重置表单数据 */
function resetForm() {
  formData.id = null
  formData.username = ''
  formData.password = ''
  formData.realName = ''
  formData.phone = ''
  formData.email = ''
  formData.roleId = ''
  formData.status = 1
}

/** 新增用户 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑用户 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    phone: row.phone,
    email: row.email,
    roleId: row.roleId,
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交表单（新增/编辑） */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateUser(formData)
      ElMessage.success('更新用户成功')
    } else {
      await addUser(formData)
      ElMessage.success('新增用户成功')
    }
    dialogVisible.value = false
    fetchUserList()
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新用户失败' : '新增用户失败')
  } finally {
    submitLoading.value = false
  }
}

/** 删除用户 */
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除用户成功')
      fetchUserList()
    } catch (err) {
      ElMessage.error('删除用户失败')
    }
  }).catch(() => {})
}

// 页面挂载时加载数据
onMounted(() => {
  fetchUserList()
  fetchRoleList()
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
