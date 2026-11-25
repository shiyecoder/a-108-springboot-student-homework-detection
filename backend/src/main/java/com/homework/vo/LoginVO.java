package com.homework.vo;

import lombok.Data;

/**
 * 登录响应视图对象（包含令牌和用户信息）
 */
@Data
public class LoginVO {

    /** JWT令牌 */
    private String token;

    /** 用户信息 */
    private UserVO user;
}
