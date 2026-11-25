package com.homework.vo;

import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 菜单视图对象（用于前端菜单树渲染）
 */
@Data
public class MenuVO {

    /** 菜单ID */
    private Long id;

    /** 菜单名称 */
    private String menuName;

    /** 路由路径 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 父菜单ID */
    private Long parentId;

    /** 排序序号 */
    private Integer sortOrder;

    /** 是否可见（0-隐藏，1-显示） */
    private Integer visible;

    /** 创建时间 */
    private Date createTime;

    /** 子菜单列表 */
    private List<MenuVO> children;
}
