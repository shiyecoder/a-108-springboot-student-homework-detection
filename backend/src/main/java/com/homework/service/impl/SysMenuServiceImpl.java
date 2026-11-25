package com.homework.service.impl;

import com.homework.entity.SysMenu;
import com.homework.mapper.SysMenuMapper;
import com.homework.service.SysMenuService;
import com.homework.vo.MenuVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单服务实现类
 * <p>
 * 实现菜单模块的业务逻辑，核心功能包括：
 * - 菜单树的递归构建（将扁平的菜单列表转换为树形结构）
 * - 角色菜单权限的分配与查询
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 获取完整菜单树
     * <p>
     * 查询所有菜单记录，然后通过递归算法构建树形结构。
     * 顶级菜单的 parentId 为 0。
     * </p>
     */
    @Override
    public List<MenuVO> getMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildMenuTree(allMenus);
    }

    /**
     * 根据角色ID获取菜单树
     * <p>
     * 通过角色菜单关联表查询该角色拥有权限的菜单，
     * 然后构建为树形结构返回给前端用于侧边栏渲染。
     * </p>
     */
    @Override
    public List<MenuVO> getMenuTreeByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return buildMenuTree(menus);
    }

    /**
     * 根据ID查询菜单详情
     */
    @Override
    public SysMenu getMenuById(Long id) {
        SysMenu menu = sysMenuMapper.findById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        return menu;
    }

    /**
     * 新增菜单
     */
    @Override
    public void addMenu(SysMenu menu) {
        menu.setCreateTime(new Date());
        sysMenuMapper.insert(menu);
        log.info("新增菜单成功: {}", menu.getMenuName());
    }

    /**
     * 更新菜单
     */
    @Override
    public void updateMenu(SysMenu menu) {
        SysMenu existMenu = sysMenuMapper.findById(menu.getId());
        if (existMenu == null) {
            throw new RuntimeException("菜单不存在");
        }
        sysMenuMapper.update(menu);
        log.info("更新菜单成功: id={}", menu.getId());
    }

    /**
     * 删除菜单
     * <p>
     * 删除菜单前不做子菜单校验，由前端控制删除逻辑。
     * </p>
     */
    @Override
    public void deleteMenu(Long id) {
        SysMenu menu = sysMenuMapper.findById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        sysMenuMapper.deleteById(id);
        log.info("删除菜单成功: id={}", id);
    }

    /**
     * 获取角色已分配的菜单ID列表
     */
    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return sysMenuMapper.findMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单权限
     * <p>
     * 使用事务保证操作的原子性：
     * 1. 先删除该角色原有的所有菜单权限关联
     * 2. 再批量插入新的菜单权限关联
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 删除角色原有的菜单权限
        sysMenuMapper.deleteRoleMenuByRoleId(roleId);

        // 批量插入新的菜单权限
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                sysMenuMapper.insertRoleMenu(roleId, menuId);
            }
        }

        log.info("角色菜单权限分配成功: roleId={}, menuCount={}", roleId, menuIds != null ? menuIds.size() : 0);
    }

    /**
     * 构建菜单树
     * <p>
     * 将扁平的菜单列表转换为树形结构：
     * 1. 先将所有菜单实体转换为菜单视图对象（MenuVO）
     * 2. 找出所有顶级菜单（parentId == 0）
     * 3. 递归为每个顶级菜单查找并设置子菜单
     * </p>
     *
     * @param menuList 扁平的菜单列表
     * @return 树形结构的菜单列表
     */
    private List<MenuVO> buildMenuTree(List<SysMenu> menuList) {
        // 将实体列表转换为视图对象列表
        List<MenuVO> voList = new ArrayList<>();
        for (SysMenu menu : menuList) {
            MenuVO vo = convertToMenuVO(menu);
            voList.add(vo);
        }

        // 筛选顶级菜单并递归构建子树
        List<MenuVO> tree = new ArrayList<>();
        for (MenuVO vo : voList) {
            if (vo.getParentId() == null || vo.getParentId() == 0L) {
                // 递归查找并设置子菜单
                vo.setChildren(findChildren(vo.getId(), voList));
                tree.add(vo);
            }
        }

        return tree;
    }

    /**
     * 递归查找子菜单
     * <p>
     * 从视图对象列表中找出指定父菜单ID的所有子菜单，
     * 并递归为每个子菜单继续查找其下级子菜单，实现多级菜单树的构建。
     * </p>
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单视图对象列表
     * @return 子菜单列表
     */
    private List<MenuVO> findChildren(Long parentId, List<MenuVO> allMenus) {
        List<MenuVO> children = new ArrayList<>();
        for (MenuVO menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                // 递归查找当前子菜单的下级子菜单
                menu.setChildren(findChildren(menu.getId(), allMenus));
                children.add(menu);
            }
        }
        return children;
    }

    /**
     * 将菜单实体转换为菜单视图对象
     *
     * @param menu 菜单实体
     * @return 菜单视图对象
     */
    private MenuVO convertToMenuVO(SysMenu menu) {
        MenuVO vo = new MenuVO();
        vo.setId(menu.getId());
        vo.setMenuName(menu.getMenuName());
        vo.setPath(menu.getPath());
        vo.setComponent(menu.getComponent());
        vo.setIcon(menu.getIcon());
        vo.setParentId(menu.getParentId());
        vo.setSortOrder(menu.getSortOrder());
        vo.setVisible(menu.getVisible());
        vo.setCreateTime(menu.getCreateTime());
        return vo;
    }
}
