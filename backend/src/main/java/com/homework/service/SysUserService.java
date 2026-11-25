package com.homework.service;

import com.homework.common.PageResult;
import com.homework.dto.LoginDTO;
import com.homework.dto.PasswordDTO;
import com.homework.dto.RegisterDTO;
import com.homework.dto.UserDTO;
import com.homework.vo.LoginVO;
import com.homework.vo.UserVO;

/**
 * 系统用户服务接口
 * <p>
 * 定义用户模块的所有业务操作，包括：
 * - 认证相关：登录、注册
 * - 用户管理：增删改查、分页列表
 * - 个人中心：修改资料、修改密码、更新头像
 * </p>
 *
 * @author homework
 */
public interface SysUserService {

    /**
     * 用户登录
     * 验证用户名和密码，生成JWT令牌并返回登录信息
     *
     * @param dto 登录请求参数（用户名、密码）
     * @return 登录响应信息（JWT令牌 + 用户信息）
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     * 校验用户名唯一性，加密密码后创建新用户
     *
     * @param dto 注册请求参数（用户名、密码、真实姓名等）
     */
    void register(RegisterDTO dto);

    /**
     * 获取当前登录用户信息
     *
     * @param userId 当前登录用户ID
     * @return 用户视图对象（不含密码等敏感信息）
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 分页查询用户列表（管理员用户管理页面）
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param username 用户名（模糊查询，可选）
     * @param realName 真实姓名（模糊查询，可选）
     * @param roleId   角色ID（精确查询，可选）
     * @return 分页结果（包含用户列表和分页信息）
     */
    PageResult<UserVO> getUserList(Integer pageNum, Integer pageSize, String username, String realName, Long roleId);

    /**
     * 新增用户（管理员操作）
     *
     * @param dto 用户信息
     */
    void addUser(UserDTO dto);

    /**
     * 更新用户信息（管理员操作）
     *
     * @param dto 用户信息（必须包含用户ID）
     */
    void updateUser(UserDTO dto);

    /**
     * 删除用户（管理员操作）
     *
     * @param id 用户ID
     */
    void deleteUser(Long id);

    /**
     * 更新个人资料（用户自己操作）
     *
     * @param userId 当前登录用户ID
     * @param dto    要更新的个人资料信息
     */
    void updateProfile(Long userId, UserDTO dto);

    /**
     * 修改密码（用户自己操作）
     *
     * @param userId 当前登录用户ID
     * @param dto    修改密码参数（旧密码、新密码）
     */
    void updatePassword(Long userId, PasswordDTO dto);

    /**
     * 更新用户头像
     *
     * @param userId 用户ID
     * @param avatar 新头像文件路径
     */
    void updateAvatar(Long userId, String avatar);
}
