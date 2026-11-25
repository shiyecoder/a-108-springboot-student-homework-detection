<template>
  <!-- 菜单管理页面 -->
  <div class="page-container">
    <div class="page-header">
      <h3 class="page-title">菜单管理</h3>
      <el-button type="primary" :icon="Plus" @click="handleAdd(null)">新增顶级菜单</el-button>
    </div>

    <!-- 菜单树形表格 -->
    <el-table
      v-loading="loading"
      :data="filteredMenuTree"
      row-key="id"
      :tree-props="{ children: 'children' }"
      default-expand-all
      stripe
      border
    >
      <el-table-column prop="menuName" label="菜单名称" show-overflow-tooltip />
      <el-table-column prop="path" label="路由路径" show-overflow-tooltip />
      <el-table-column prop="component" label="组件路径" show-overflow-tooltip />
      <el-table-column label="图标" align="center">
        <template #default="{ row }">
          <el-icon v-if="row.icon" :size="18">
            <component :is="row.icon" />
          </el-icon>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" align="center" />
      <el-table-column label="是否可见" align="center">
        <template #default="{ row }">
          <el-tag :type="row.visible === 1 ? 'success' : 'info'">
            {{ row.visible === 1 ? '显示' : '隐藏' }}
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
            <el-button type="success" link :icon="Plus" @click="handleAdd(row)">添加子菜单</el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDelete(row)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="520px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="parentMenuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            placeholder="请选择上级菜单（留空为顶级）"
            clearable
            check-strictly
            :render-after-expand="false"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="是否可见" prop="visible">
          <el-switch
            v-model="formData.visible"
            :active-value="1"
            :inactive-value="0"
            active-text="显示"
            inactive-text="隐藏"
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete } from '@element-plus/icons-vue'
import { getMenuTree, addMenu, updateMenu, deleteMenu } from '@/api/menu'
import { formatDateTime } from '@/utils/dateFormat'

// 加载状态
const loading = ref(false)
const submitLoading = ref(false)

// 菜单树数据
const menuTree = ref([])

// 对话框状态
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 表单数据
const formData = reactive({
  id: null,
  menuName: '',
  parentId: null,
  path: '',
  component: '',
  icon: '',
  sortOrder: 0,
  visible: 1
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

/** 过滤掉"菜单管理"节点后的菜单树（用于表格展示） */
const filteredMenuTree = computed(() => {
  return filterMenuTree(menuTree.value)
})

/** 上级菜单选项（包含顶级选项，过滤掉菜单管理） */
const parentMenuOptions = computed(() => {
  return filterMenuTree(menuTree.value)
})

/** 递归过滤菜单树，移除"菜单管理"节点 */
function filterMenuTree(menus) {
  if (!menus) return []
  return menus
    .filter(menu => menu.menuName !== '菜单管理')
    .map(menu => ({
      ...menu,
      children: menu.children ? filterMenuTree(menu.children) : []
    }))
}

/** 获取菜单树数据 */
async function fetchMenuTree() {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuTree.value = res.data || []
  } catch (err) {
    ElMessage.error('获取菜单列表失败')
  } finally {
    loading.value = false
  }
}

/** 重置表单 */
function resetForm() {
  formData.id = null
  formData.menuName = ''
  formData.parentId = null
  formData.path = ''
  formData.component = ''
  formData.icon = ''
  formData.sortOrder = 0
  formData.visible = 1
}

/** 新增菜单（parentRow 为 null 时新增顶级菜单） */
function handleAdd(parentRow) {
  resetForm()
  isEdit.value = false
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  dialogVisible.value = true
}

/** 编辑菜单 */
function handleEdit(row) {
  resetForm()
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId || null,
    path: row.path,
    component: row.component,
    icon: row.icon,
    sortOrder: row.sortOrder,
    visible: row.visible
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (isEdit.value) {
      await updateMenu(formData)
      ElMessage.success('更新菜单成功')
    } else {
      await addMenu(formData)
      ElMessage.success('新增菜单成功')
    }
    dialogVisible.value = false
    fetchMenuTree()
  } catch (err) {
    ElMessage.error(isEdit.value ? '更新菜单失败' : '新增菜单失败')
  } finally {
    submitLoading.value = false
  }
}

/** 删除菜单 */
function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除菜单「${row.menuName}」吗？删除后子菜单也将被删除。`, '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMenu(row.id)
      ElMessage.success('删除菜单成功')
      fetchMenuTree()
    } catch (err) {
      ElMessage.error('删除菜单失败')
    }
  }).catch(() => {})
}

// 页面挂载时加载数据
onMounted(() => {
  fetchMenuTree()
})
</script>

<style lang="scss" scoped>
.page-container {
  :deep(.el-table) {
    .el-table__row {
      .el-icon {
        color: var(--primary-light);
      }
    }
  }
}
</style>
