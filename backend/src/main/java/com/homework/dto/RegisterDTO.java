package com.homework.dto;

import lombok.Data;

/**
 * 用户注册请求数据传输对象
 */
@Data
public class RegisterDTO {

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
}
