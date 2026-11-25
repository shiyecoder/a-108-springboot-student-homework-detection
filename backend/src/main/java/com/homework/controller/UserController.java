package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.dto.PasswordDTO;
import com.homework.dto.UserDTO;
import com.homework.service.SysUserService;
import com.homework.util.FileUtil;
import com.homework.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户管理控制器
 * <p>
 * 处理用户管理相关请求，包括：
 * - 管理员操作：用户列表查询、新增/编辑/删除用户
 * - 个人操作：修改个人资料、修改密码、上传头像
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private FileUtil fileUtil;

    /**
     * 分页查询用户列表
     * <p>
     * 管理员用于用户管理页面，支持按用户名、真实姓名、角色进行筛选。
     * </p>
     *
     * @param pageNum  当前页码（默认1）
     * @param pageSize 每页条数（默认10）
     * @param username 用户名（模糊查询，可选）
     * @param realName 真实姓名（模糊查询，可选）
     * @param roleId   角色ID（精确查询，可选）
     * @return 分页用户列表
     */
    @GetMapping("/list")
    public Result<PageResult<UserVO>> getUserList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) Long roleId) {
        PageResult<UserVO> pageResult = sysUserService.getUserList(pageNum, pageSize, username, realName, roleId);
        return Result.success(pageResult);
    }

    /**
     * 新增用户（管理员操作）
     *
     * @param dto 用户信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Void> addUser(@RequestBody UserDTO dto) {
        sysUserService.addUser(dto);
        return Result.success();
    }

    /**
     * 更新用户信息（管理员操作）
     *
     * @param dto 用户信息（必须包含用户ID）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody UserDTO dto) {
        sysUserService.updateUser(dto);
        return Result.success();
    }

    /**
     * 删除用户（管理员操作）
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return Result.success();
    }

    /**
     * 更新个人资料
     * <p>
     * 用户修改自己的真实姓名、手机号、邮箱等个人信息。
     * 从请求属性中获取当前登录用户ID，确保只能修改自己的资料。
     * </p>
     *
     * @param dto     个人资料信息
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        sysUserService.updateProfile(userId, dto);
        return Result.success();
    }

    /**
     * 修改密码
     * <p>
     * 用户修改自己的登录密码，需要提供旧密码进行验证。
     * </p>
     *
     * @param dto     修改密码参数（旧密码、新密码）
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody PasswordDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        sysUserService.updatePassword(userId, dto);
        return Result.success();
    }

    /**
     * 上传用户头像
     * <p>
     * 接收前端上传的头像文件，保存到服务器后更新用户头像路径。
     * 文件存储在 avatar 子目录下，按日期分目录管理。
     * </p>
     *
     * @param file    头像文件
     * @param request HTTP请求对象
     * @return 头像文件的相对路径
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        if (file.isEmpty()) {
            return Result.error("请选择要上传的头像文件");
        }

        // 上传文件到 avatar 子目录
        String avatarPath = fileUtil.upload(file, "avatar");

        // 更新用户头像路径
        sysUserService.updateAvatar(userId, avatarPath);

        return Result.success("头像上传成功", avatarPath);
    }
}
