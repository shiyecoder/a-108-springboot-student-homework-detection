package com.homework.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 * 对应数据库表：sys_menu
 */
@Data
public class SysMenu {

    /** 菜单主键ID */
    private Long id;

    /** 菜单名称 */
    private String menuName;

    /** 路由路径 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 父菜单ID（顶级菜单为0） */
    private Long parentId;

    /** 排序序号 */
    private Integer sortOrder;

    /** 是否可见（0-隐藏，1-显示） */
    private Integer visible;

    /** 创建时间 */
    private Date createTime;

    /** 子菜单列表（非数据库字段） */
    private transient List<SysMenu> children;
}
