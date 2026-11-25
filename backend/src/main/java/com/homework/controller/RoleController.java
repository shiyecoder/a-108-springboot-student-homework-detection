package com.homework.controller;

import com.homework.common.Result;
import com.homework.entity.SysRole;
import com.homework.service.SysRoleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * <p>
 * 处理角色管理相关请求，包括角色的增删改查。
 * 仅管理员有权限访问此模块（由前端路由权限控制）。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 查询角色列表
     * 支持按角色名称模糊查询，不传参数则查询全部角色
     *
     * @param roleName 角色名称（可选）
     * @return 角色列表
     */
    @GetMapping("/list")
    public Result<List<SysRole>> getRoleList(@RequestParam(required = false) String roleName) {
        List<SysRole> roleList = sysRoleService.getRoleList(roleName);
        return Result.success(roleList);
    }

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    public Result<SysRole> getRoleById(@PathVariable Long id) {
        SysRole role = sysRoleService.getRoleById(id);
        return Result.success(role);
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Void> addRole(@RequestBody SysRole role) {
        sysRoleService.addRole(role);
        return Result.success();
    }

    /**
     * 更新角色
     *
     * @param role 角色信息（必须包含角色ID）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> updateRole(@RequestBody SysRole role) {
        sysRoleService.updateRole(role);
        return Result.success();
    }

    /**
     * 删除角色
     * <p>
     * 如果该角色下还有关联用户，则不允许删除。
     * </p>
     *
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return Result.success();
    }
}
