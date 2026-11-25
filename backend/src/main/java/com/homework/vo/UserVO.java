package com.homework.vo;

import lombok.Data;
import java.util.Date;

/**
 * 用户信息视图对象（返回给前端，不包含密码等敏感信息）
 */
@Data
public class UserVO {

    /** 用户ID */
    private Long id;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 头像地址 */
    private String avatar;

    /** 手机号码 */
    private String phone;

    /** 邮箱地址 */
    private String email;

    /** 学号 */
    private String studentNo;

    /** 工号 */
    private String staffNo;

    /** 专业 */
    private String major;

    /** 角色标识 */
    private String roleKey;

    /** 角色ID */
    private Long roleId;

    /** 角色名称 */
    private String roleName;

    /** 账号状态（0-禁用，1-正常） */
    private Integer status;

    /** 创建时间 */
    private Date createTime;
}
