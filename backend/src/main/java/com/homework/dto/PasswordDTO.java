package com.homework.dto;

import lombok.Data;

/**
 * 修改密码请求数据传输对象
 */
@Data
public class PasswordDTO {

    /** 旧密码 */
    private String oldPassword;

    /** 新密码 */
    private String newPassword;
}
