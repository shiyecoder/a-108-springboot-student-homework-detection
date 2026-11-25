package com.homework.mapper;

import com.homework.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色Mapper接口
 * 对应数据库表：sys_role
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 根据ID查询角色
     */
    SysRole findById(Long id);

    /**
     * 根据角色标识键查询角色
     */
    SysRole findByRoleKey(String roleKey);

    /**
     * 条件查询角色列表
     */
    List<SysRole> findList(@Param("roleName") String roleName);

    /**
     * 新增角色
     */
    int insert(SysRole role);

    /**
     * 更新角色
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     */
    int deleteById(Long id);
}
