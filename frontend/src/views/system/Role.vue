<template>
  <!-- 角色管理页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">角色管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd">新增角色</el-button>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="queryParams.roleName"
        placeholder="请输入角色名称"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="handleReset">重置</el-button>
    </div>

    <!-- 角色列表表格 -->
    <el-table v-loading="loading" :data="roleList" stripe border>
      <el-table-column prop="roleName" label="角色名称" show-overflow-tooltip />
      <el-table-column prop="roleKey" label="角色标识" show-overflow-tooltip />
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
            <el-button type="warning" link :icon="Setting" @click="handleAssignMenu(row)">分配菜单</el-button>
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
      @size-change="fetchRoleList"
      @current-change="fetchRoleList"
    />

    <!-- 新增/编辑角色对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="480px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识（如 admin）" />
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

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      :title="`分配菜单 - ${currentRole.roleName}`"
      width="500px"
      destroy-on-close
    >
      <el-tree
        ref="menuTreeRef"
        :data="filteredMenuTree"
        :props="{ label: 'menuName', children: 'children' }"
        show-checkbox
        node-key="id"
        default-expand-all
        check-strictly
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="menuSubmitLoading" @click="handleMenuSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, Edit, Delete, Setting } from '@element-plus/icons-vue'
import { getRoleList, addRole, updateRole, deleteRole, getRoleMenus, assignRoleMenus } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import { formatDateTime } from '@/utils/dateFormat'

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)
const menuSubmitLoading = ref(false)

// 角色列表数据
const roleList = ref([])
const total = ref(0)

// 查询参数
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})

// 角色表单对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const formData = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  status: 1
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 菜单分配对话框
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTree = ref([])
const currentRole = reactive({ id: null, roleName: '' })

/** 过滤掉"菜单管理"菜单项 */
const filteredMenuTree = computed(() => {
  return filterMenuTree(menuTree.value)
})

/** 递归过滤菜单树，移除"菜单管理"节点 */
function filterMenuTree(menus) {
  return menus
    .filter(menu => menu.menuName !== '菜单管理')
    .map(menu => ({
      ...menu,
      children: menu.children ? filterMenuTree(menu.children) : []
    }))
}

/** 获取角色列表 */
async function fetchRoleList() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    roleList.value = res.data || []
    total.value = Array.isArray(res.data) ? res.data.length : 0
  } catch (err) {
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

/** 搜索 */
function handleSearch() {
  queryParams.pageNum = 1
  fetchRoleList()
}

/** 重置搜索条件 */
function handleReset() {
  queryParams.roleName = ''
  queryParams.pageNum = 1
  fetchRoleList()
}

/** 重置表单 */
function resetForm() {
  formData.id = null
  formData.roleName = ''
  formData.roleKey = ''
  formData.status = 1
}

/** 新增角色 */
function handleAdd() {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/** 编辑角色 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    status: row.status
  })
  dialogVisible.value = true
}

/** 提交角色表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateRole(formData)
      ElMessage.success('更新角色成功')
    } else {
      await addRole(formData)
      ElMessage.success('新增角色成功')
    }
    dialogVisible.value = false
    fetchRoleList()
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新角色失败' : '新增角色失败')
  } finally {
    submitLoading.value = false
  }
}

/** 删除角色 */
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除角色「${row.roleName}」吗？`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(row.id)
      ElMessage.success('删除角色成功')
      fetchRoleList()
    } catch (err) {
      ElMessage.error('删除角色失败')
    }
  }).catch(() => {})
}

/** 打开分配菜单对话框 */
async function handleAssignMenu(row) {
  currentRole.id = row.id
  currentRole.roleName = row.roleName
  menuDialogVisible.value = true

  try {
    // 加载菜单树
    const treeRes = await getMenuTree()
    menuTree.value = treeRes.data || []

    // 加载当前角色已分配的菜单ID
    const menuRes = await getRoleMenus(row.id)
    const checkedIds = menuRes.data || []

    // 等待 DOM 更新后设置选中状态
    setTimeout(() => {
      if (menuTreeRef.value) {
        menuTreeRef.value.setCheckedKeys(checkedIds)
      }
    }, 100)
  } catch (err) {
    ElMessage.error('加载菜单数据失败')
  }
}

/** 保存菜单分配 */
async function handleMenuSubmit() {
  if (!menuTreeRef.value) return
  menuSubmitLoading.value = true
  try {
    // 获取选中和半选中的菜单ID
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const menuIds = [...checkedKeys, ...halfCheckedKeys]

    await assignRoleMenus({
      roleId: currentRole.id,
      menuIds
    })
    ElMessage.success('分配菜单成功')
    menuDialogVisible.value = false
  } catch (err) {
    ElMessage.error('分配菜单失败')
  } finally {
    menuSubmitLoading.value = false
  }
}

// 页面挂载时加载数据
onMounted(() => {
  fetchRoleList()
})
</script>

<style lang="scss" scoped>
.page-container {
  :deep(.el-tree) {
    background: transparent;

    .el-tree-node__content {
      height: 36px;
    }
  }
}
</style>
