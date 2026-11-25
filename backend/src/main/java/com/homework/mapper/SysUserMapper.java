package com.homework.mapper;

import com.homework.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户Mapper接口
 * 对应数据库表：sys_user
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据ID查询用户
     */
    SysUser findById(Long id);

    /**
     * 根据用户名查询用户
     */
    SysUser findByUsername(String username);

    /**
     * 条件查询用户列表（管理员用户管理页面）
     */
    List<SysUser> findList(@Param("username") String username,
                           @Param("realName") String realName,
                           @Param("roleId") Long roleId);

    /**
     * 新增用户
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     */
    int update(SysUser user);

    /**
     * 根据ID删除用户
     */
    int deleteById(Long id);

    /**
     * 更新用户头像
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 更新用户密码
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 根据角色ID统计用户数量
     */
    int countByRoleId(Long roleId);

    /**
     * 统计用户总数
     */
    int countTotal();
}
