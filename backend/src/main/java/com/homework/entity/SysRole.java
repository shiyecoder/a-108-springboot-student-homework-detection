package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 系统角色实体类
 * 对应数据库表：sys_role
 */
@Data
public class SysRole {

    /** 角色主键ID */
    private Long id;

    /** 角色名称（如：管理员、教师、学生） */
    private String roleName;

    /** 角色标识键（如：admin、teacher、student） */
    private String roleKey;

    /** 角色状态（0-禁用，1-正常） */
    private Integer status;

    /** 创建时间 */
    private Date createTime;
}
