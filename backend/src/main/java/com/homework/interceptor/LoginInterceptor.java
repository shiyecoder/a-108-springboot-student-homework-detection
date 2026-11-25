package com.homework.interceptor;

import com.alibaba.fastjson2.JSON;
import com.homework.common.Constants;
import com.homework.common.Result;
import com.homework.util.JwtUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 登录认证拦截器
 * <p>
 * 实现 HandlerInterceptor 接口，在请求到达 Controller 之前进行 JWT Token 校验。
 * 工作流程：
 * 1. 从请求头中获取 Authorization 字段（格式为 "Bearer {token}" 或直接传 token）
 * 2. 调用 JwtUtil 验证 Token 的合法性和有效期
 * 3. 验证通过：从 Token 中提取用户信息（userId、roleKey），存入 request 属性中，
 *    后续 Controller 可以直接从 request 中获取当前登录用户信息
 * 4. 验证失败：返回 401 状态码和 JSON 格式的错误信息，阻止请求继续执行
 * </p>
 * <p>
 * 排除路径（在 WebMvcConfig 中配置）：
 * - /api/auth/**：登录注册接口不需要 Token
 * - /api/file/download/**：文件下载接口
 * - /upload/**：静态资源
 * </p>
 *
 * @author homework
 */
@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    /** 注入 JWT 工具类 */
    @Resource
    private JwtUtil jwtUtil;

    /**
     * 请求预处理方法
     * <p>
     * 在 Controller 方法执行之前调用。返回 true 表示放行，返回 false 表示拦截。
     * 从请求头中提取并校验 JWT Token，校验通过后将用户信息存入 request 属性。
     * </p>
     *
     * @param request  HTTP 请求对象
     * @param response HTTP 响应对象
     * @param handler  处理器对象
     * @return true-放行请求；false-拦截请求
     * @throws Exception 处理过程中的异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 预检请求直接放行（CORS 跨域预检）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头中获取 Authorization 字段
        String token = request.getHeader("Authorization");

        // 如果 Token 为空，返回 401 未授权错误
        if (StringUtils.isBlank(token)) {
            log.warn("请求未携带 Token，请求路径: {}", request.getRequestURI());
            writeUnauthorizedResponse(response, "未登录或登录已过期，请重新登录");
            return false;
        }

        // 去除 "Bearer " 前缀（如果存在）
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证 Token 的合法性
        Claims claims = jwtUtil.validateToken(token);
        if (claims == null) {
            log.warn("Token 验证失败，请求路径: {}", request.getRequestURI());
            writeUnauthorizedResponse(response, "登录已过期，请重新登录");
            return false;
        }

        // Token 验证通过，将用户信息存入 request 属性中
        // 后续 Controller 可通过 request.getAttribute() 获取
        Long userId = Long.valueOf(claims.get("userId").toString());
        String roleKey = claims.get("roleKey").toString();

        request.setAttribute(Constants.REQUEST_USER_ID, userId);
        request.setAttribute(Constants.REQUEST_ROLE_KEY, roleKey);

        log.debug("Token 验证通过，用户ID: {}, 角色: {}, 请求路径: {}", userId, roleKey, request.getRequestURI());
        return true;
    }

    /**
     * 向客户端写入 401 未授权的 JSON 响应
     * <p>
     * 当 Token 校验失败时调用此方法，设置响应状态码为 401，
     * 并以 JSON 格式返回错误信息，前端根据 401 状态码跳转到登录页面。
     * </p>
     *
     * @param response HTTP 响应对象
     * @param message  错误提示信息
     * @throws IOException 写入响应时的 IO 异常
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(401, message);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
