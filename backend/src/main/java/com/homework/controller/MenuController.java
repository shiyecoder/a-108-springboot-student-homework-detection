package com.homework.controller;

import com.homework.common.Result;
import com.homework.entity.SysMenu;
import com.homework.service.SysMenuService;
import com.homework.vo.MenuVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 菜单管理控制器
 * <p>
 * 处理菜单管理相关请求，包括：
 * - 菜单的增删改查
 * - 菜单树查询（全量 / 按角色）
 * - 角色菜单权限分配
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 获取完整菜单树
     * <p>
     * 查询所有菜单并以树形结构返回，用于菜单管理页面的展示。
     * </p>
     *
     * @return 菜单树列表
     */
    @GetMapping("/tree")
    public Result<List<MenuVO>> getMenuTree() {
        List<MenuVO> menuTree = sysMenuService.getMenuTree();
        return Result.success(menuTree);
    }

    /**
     * 根据角色ID获取菜单树
     * <p>
     * 查询指定角色拥有权限的菜单并以树形结构返回，
     * 用于前端侧边栏菜单的动态渲染。
     * </p>
     *
     * @param roleId 角色ID
     * @return 该角色的菜单树列表
     */
    @GetMapping("/roleTree/{roleId}")
    public Result<List<MenuVO>> getMenuTreeByRoleId(@PathVariable Long roleId) {
        List<MenuVO> menuTree = sysMenuService.getMenuTreeByRoleId(roleId);
        return Result.success(menuTree);
    }

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getMenuById(@PathVariable Long id) {
        SysMenu menu = sysMenuService.getMenuById(id);
        return Result.success(menu);
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Void> addMenu(@RequestBody SysMenu menu) {
        sysMenuService.addMenu(menu);
        return Result.success();
    }

    /**
     * 更新菜单
     *
     * @param menu 菜单信息（必须包含菜单ID）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> updateMenu(@RequestBody SysMenu menu) {
        sysMenuService.updateMenu(menu);
        return Result.success();
    }

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        sysMenuService.deleteMenu(id);
        return Result.success();
    }

    /**
     * 获取角色已分配的菜单ID列表
     * <p>
     * 用于角色菜单权限编辑页面，回显该角色已勾选的菜单项。
     * </p>
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    @GetMapping("/roleMenuIds/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = sysMenuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /**
     * 为角色分配菜单权限
     * <p>
     * 接收角色ID和菜单ID列表，重新分配该角色的菜单权限。
     * 请求体格式：{"roleId": 1, "menuIds": [1, 2, 3]}
     * </p>
     *
     * @param params 包含 roleId 和 menuIds 的请求体
     * @return 操作结果
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result<Void> assignMenus(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        List<Long> menuIds = new ArrayList<>();

        Object menuIdsObj = params.get("menuIds");
        if (menuIdsObj instanceof List) {
            for (Object id : (List<?>) menuIdsObj) {
                menuIds.add(Long.valueOf(id.toString()));
            }
        }

        sysMenuService.assignMenus(roleId, menuIds);
        return Result.success();
    }
}
