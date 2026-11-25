package com.homework.dto;

import lombok.Data;

/**
 * 用户信息数据传输对象（用于新增/编辑用户）
 */
@Data
public class UserDTO {

    /** 用户ID（编辑时必传） */
    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 真实姓名 */
    private String realName;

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

    /** 角色ID */
    private Long roleId;

    /** 账号状态（0-禁用，1-正常） */
    private Integer status;
}
