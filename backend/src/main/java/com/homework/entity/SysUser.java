package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 系统用户实体类
 * 对应数据库表：sys_user
 */
@Data
public class SysUser {

    /** 用户主键ID */
    private Long id;

    /** 用户名（登录账号） */
    private String username;

    /** 密码（加密存储） */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 头像地址 */
    private String avatar;

    /** 手机号码 */
    private String phone;

    /** 邮箱地址 */
    private String email;

    /** 学号（学生角色使用） */
    private String studentNo;

    /** 工号（教师角色使用） */
    private String staffNo;

    /** 专业 */
    private String major;

    /** 角色ID（关联sys_role表） */
    private Long roleId;

    /** 账号状态（0-禁用，1-正常） */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;
}
