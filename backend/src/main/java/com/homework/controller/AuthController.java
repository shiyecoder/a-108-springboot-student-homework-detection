package com.homework.controller;

import com.homework.common.Result;
import com.homework.dto.LoginDTO;
import com.homework.dto.RegisterDTO;
import com.homework.service.SysUserService;
import com.homework.vo.LoginVO;
import com.homework.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 * <p>
 * 处理用户登录、注册和获取当前用户信息等认证相关请求。
 * 登录和注册接口不需要携带 Token，获取用户信息接口需要登录后才能访问。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    /**
     * 用户登录
     * <p>
     * 验证用户名和密码，成功后返回 JWT Token 和用户信息。
     * 前端需要将 Token 保存到本地存储，后续请求在 Authorization 头中携带。
     * </p>
     *
     * @param dto 登录请求参数（用户名、密码）
     * @return JWT令牌和用户信息
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO dto) {
        LoginVO loginVO = sysUserService.login(dto);
        return Result.success("登录成功", loginVO);
    }

    /**
     * 用户注册
     * <p>
     * 创建新用户账号，注册成功后需要使用登录接口获取 Token。
     * </p>
     *
     * @param dto 注册请求参数（用户名、密码、真实姓名等）
     * @return 操作结果
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterDTO dto) {
        sysUserService.register(dto);
        return Result.success("注册成功", null);
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 从请求属性中获取登录拦截器设置的用户ID，查询并返回用户详细信息。
     * 此接口需要登录后才能访问（需携带有效的 JWT Token）。
     * </p>
     *
     * @param request HTTP请求对象（包含拦截器设置的用户ID）
     * @return 当前登录用户信息
     */
    @GetMapping("/info")
    public Result<UserVO> getCurrentUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO userVO = sysUserService.getCurrentUser(userId);
        return Result.success(userVO);
    }
}
