package com.homework.mapper;

import com.homework.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单Mapper接口
 * 对应数据库表：sys_menu
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 根据ID查询菜单
     */
    SysMenu findById(Long id);

    /**
     * 查询所有菜单
     */
    List<SysMenu> findAll();

    /**
     * 根据角色ID查询菜单列表（关联sys_role_menu表）
     */
    List<SysMenu> findByRoleId(Long roleId);

    /**
     * 新增菜单
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     */
    int deleteById(Long id);

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);

    /**
     * 根据角色ID删除角色菜单关联
     */
    int deleteRoleMenuByRoleId(Long roleId);

    /**
     * 新增角色菜单关联
     */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
