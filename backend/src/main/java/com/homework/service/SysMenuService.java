package com.homework.service;

import com.homework.entity.SysMenu;
import com.homework.vo.MenuVO;

import java.util.List;

/**
 * 系统菜单服务接口
 * <p>
 * 定义菜单模块的所有业务操作，包括：
 * - 菜单的增删改查
 * - 菜单树构建（用于前端侧边栏渲染）
 * - 角色菜单权限分配
 * </p>
 *
 * @author homework
 */
public interface SysMenuService {

    /**
     * 获取完整菜单树
     * 查询所有菜单并构建为树形结构
     *
     * @return 菜单树列表（顶级菜单包含子菜单）
     */
    List<MenuVO> getMenuTree();

    /**
     * 根据角色ID获取菜单树
     * 查询该角色拥有权限的菜单并构建为树形结构
     *
     * @param roleId 角色ID
     * @return 该角色的菜单树列表
     */
    List<MenuVO> getMenuTreeByRoleId(Long roleId);

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu getMenuById(Long id);

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     */
    void addMenu(SysMenu menu);

    /**
     * 更新菜单
     *
     * @param menu 菜单信息（必须包含菜单ID）
     */
    void updateMenu(SysMenu menu);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void deleteMenu(Long id);

    /**
     * 获取角色已分配的菜单ID列表
     * 用于角色菜单权限编辑页面的回显
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 为角色分配菜单权限
     * 先删除角色原有的菜单权限，再批量插入新的菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
