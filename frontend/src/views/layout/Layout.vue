<template>
  <!-- 后台管理布局：侧边栏 + 顶部导航 + 主内容区 -->
  <div class="layout-container">
    <!-- 左侧侧边栏 -->
    <div class="sidebar" :class="{ 'sidebar-collapsed': isCollapsed }">
      <!-- 系统 Logo 和标题 -->
      <div class="sidebar-logo">
        <div class="logo-icon">
          <el-icon :size="isCollapsed ? 24 : 28"><Reading /></el-icon>
        </div>
        <span v-show="!isCollapsed" class="logo-text">作业管理系统</span>
      </div>

      <!-- 动态菜单 -->
      <el-scrollbar class="sidebar-menu-scrollbar">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapsed"
          :collapse-transition="false"
          background-color="#1b3a5c"
          text-color="rgba(255, 255, 255, 0.75)"
          active-text-color="#ffffff"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <sidebar-menu-item
            v-for="menu in menuList"
            :key="menu.id"
            :item="menu"
          />
        </el-menu>
      </el-scrollbar>
    </div>

    <!-- 右侧主区域 -->
    <div class="main-area" :class="{ 'main-area-expanded': isCollapsed }">
      <!-- 顶部导航栏 -->
      <div class="header">
        <div class="header-left">
          <!-- 折叠/展开按钮 -->
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <!-- 面包屑导航 -->
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
              {{ item.meta?.title || item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 用户信息下拉菜单 -->
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="avatarUrl" class="user-avatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.userInfo?.realName || userStore.userInfo?.username || '用户' }}</span>
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 主内容区域 -->
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import {
  Fold, Expand, UserFilled, ArrowDown,
  User, SwitchButton, Reading, HomeFilled
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import SidebarMenuItem from './SidebarMenuItem.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 侧边栏折叠状态
const isCollapsed = ref(false)

/** 切换侧边栏折叠 */
function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

/** 当前激活的菜单路径 */
const activeMenu = computed(() => route.path)

/** 面包屑导航数据，从路由匹配记录中提取 */
const breadcrumbs = computed(() => {
  const matched = route.matched.filter(
    (item) => item.meta?.title && item.path !== '/'
  )
  return matched
})

/** 过滤需要隐藏的菜单路径 */
const hiddenPaths = ['/dashboard', '/system/menu']

function filterMenus(menus) {
  return menus
    .filter(m => !hiddenPaths.includes(m.path))
    .map(m => m.children?.length
      ? { ...m, children: filterMenus(m.children) }
      : m
    )
}

/** 从 store 获取动态菜单列表（过滤掉首页和菜单管理） */
const menuList = computed(() => filterMenus(userStore.menus || []))

/** 用户头像地址（响应式） */
const avatarUrl = computed(() => {
  const avatar = userStore.avatar
  if (!avatar) return ''
  if (avatar.startsWith('http')) return avatar
  return `/api/file/download/${avatar}`
})

/** 菜单点击手动导航（不使用 el-menu 的 router 模式，避免动态路由校验失败） */
function handleMenuSelect(index) {
  if (index && index !== route.path) {
    router.push(index)
  }
}

/** 处理下拉菜单命令 */
function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      window.location.href = '/login'
    }).catch(() => {})
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
  background: #f0f2f5;
}

/* 侧边栏样式 */
.sidebar {
  width: 220px;
  background: #1b3a5c;
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: 100;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.15);
}

.sidebar-collapsed {
  width: 64px;
}

/* Logo 区域 */
.sidebar-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-icon {
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.logo-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  margin-left: 10px;
  white-space: nowrap;
  letter-spacing: 1px;
}

/* 菜单滚动区域 */
.sidebar-menu-scrollbar {
  flex: 1;
  overflow: hidden;
}

/* Element Plus 菜单样式覆盖 */
:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item) {
  &:hover {
    background: rgba(255, 255, 255, 0.08) !important;
  }

  &.is-active {
    background: #4a90d9 !important;
    color: #fff !important;
  }
}

:deep(.el-sub-menu__title) {
  &:hover {
    background: rgba(255, 255, 255, 0.08) !important;
  }
}

/* 右侧主区域 */
.main-area {
  margin-left: 220px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.3s ease;
}

.main-area-expanded {
  margin-left: 64px;
}

/* 顶部导航栏 */
.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 99;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #2c3e50;
  transition: color 0.2s;

  &:hover {
    color: #4a90d9;
  }
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;

  &:hover {
    background: #f5f7fa;
  }
}

.user-avatar {
  background: #4a90d9;
  flex-shrink: 0;
}

.username {
  margin-left: 8px;
  font-size: 14px;
  color: #2c3e50;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  margin-left: 4px;
  font-size: 12px;
  color: #8c939d;
}

/* 主内容区域 */
.main-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
}

</style>
