package com.homework.service.impl;

import com.homework.entity.SysRole;
import com.homework.mapper.SysRoleMapper;
import com.homework.mapper.SysUserMapper;
import com.homework.service.SysRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统角色服务实现类
 * <p>
 * 实现角色模块的增删改查业务逻辑。
 * 删除角色时会校验该角色下是否还有关联用户，防止误删导致数据不一致。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询角色列表
     * 支持按角色名称模糊查询
     */
    @Override
    public List<SysRole> getRoleList(String roleName) {
        return sysRoleMapper.findList(roleName);
    }

    /**
     * 根据ID查询角色详情
     */
    @Override
    public SysRole getRoleById(Long id) {
        SysRole role = sysRoleMapper.findById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        return role;
    }

    /**
     * 新增角色
     * <p>
     * 校验角色标识键（roleKey）的唯一性，防止重复创建。
     * </p>
     */
    @Override
    public void addRole(SysRole role) {
        // 校验角色标识键唯一性
        SysRole existRole = sysRoleMapper.findByRoleKey(role.getRoleKey());
        if (existRole != null) {
            throw new RuntimeException("角色标识已存在");
        }

        role.setCreateTime(new Date());
        sysRoleMapper.insert(role);
        log.info("新增角色成功: {}", role.getRoleName());
    }

    /**
     * 更新角色
     * <p>
     * 如果修改了角色标识键，需要校验新标识键的唯一性。
     * </p>
     */
    @Override
    public void updateRole(SysRole role) {
        SysRole existRole = sysRoleMapper.findById(role.getId());
        if (existRole == null) {
            throw new RuntimeException("角色不存在");
        }

        // 如果修改了角色标识键，校验唯一性
        if (role.getRoleKey() != null && !role.getRoleKey().equals(existRole.getRoleKey())) {
            SysRole keyExist = sysRoleMapper.findByRoleKey(role.getRoleKey());
            if (keyExist != null) {
                throw new RuntimeException("角色标识已存在");
            }
        }

        sysRoleMapper.update(role);
        log.info("更新角色成功: id={}", role.getId());
    }

    /**
     * 删除角色
     * <p>
     * 删除前校验该角色下是否还有关联用户，
     * 如果有则不允许删除，需先将用户转移到其他角色。
     * </p>
     */
    @Override
    public void deleteRole(Long id) {
        SysRole role = sysRoleMapper.findById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }

        // 校验该角色下是否有关联用户
        int userCount = sysUserMapper.countByRoleId(id);
        if (userCount > 0) {
            throw new RuntimeException("该角色下还有" + userCount + "个用户，无法删除");
        }

        sysRoleMapper.deleteById(id);
        log.info("删除角色成功: id={}", id);
    }
}
