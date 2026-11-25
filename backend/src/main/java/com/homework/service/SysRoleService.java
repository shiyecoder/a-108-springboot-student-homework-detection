package com.homework.service;

import com.homework.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 * <p>
 * 定义角色模块的所有业务操作，包括角色的增删改查。
 * 角色用于控制用户的权限范围，系统预设三种角色：管理员、教师、学生。
 * </p>
 *
 * @author homework
 */
public interface SysRoleService {

    /**
     * 查询角色列表
     *
     * @param roleName 角色名称（模糊查询，可选）
     * @return 角色列表
     */
    List<SysRole> getRoleList(String roleName);

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole getRoleById(Long id);

    /**
     * 新增角色
     *
     * @param role 角色信息
     */
    void addRole(SysRole role);

    /**
     * 更新角色
     *
     * @param role 角色信息（必须包含角色ID）
     */
    void updateRole(SysRole role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void deleteRole(Long id);
}
