<template>
  <!-- 递归菜单项组件：支持多级菜单渲染 -->

  <!-- 有子菜单时渲染为子菜单组 -->
  <el-sub-menu v-if="item.children && item.children.length > 0" :index="item.path || String(item.id)">
    <template #title>
      <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
      <span>{{ item.menuName || item.name }}</span>
    </template>
    <!-- 递归渲染子菜单 -->
    <sidebar-menu-item
      v-for="child in item.children"
      :key="child.id"
      :item="child"
    />
  </el-sub-menu>

  <!-- 无子菜单时渲染为普通菜单项 -->
  <el-menu-item v-else :index="item.path || String(item.id)">
    <el-icon v-if="item.icon"><component :is="item.icon" /></el-icon>
    <template #title>{{ item.menuName || item.name }}</template>
  </el-menu-item>
</template>

<script setup>
/**
 * 侧边栏菜单项组件
 * 递归渲染菜单树，支持无限层级嵌套
 * item 结构：{ id, name, path, icon, children: [] }
 */
defineProps({
  item: {
    type: Object,
    required: true
  }
})
</script>
