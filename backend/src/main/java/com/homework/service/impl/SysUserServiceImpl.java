package com.homework.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.dto.LoginDTO;
import com.homework.dto.PasswordDTO;
import com.homework.dto.RegisterDTO;
import com.homework.dto.UserDTO;
import com.homework.entity.SysRole;
import com.homework.entity.SysUser;
import com.homework.mapper.SysRoleMapper;
import com.homework.mapper.SysUserMapper;
import com.homework.service.SysUserService;
import com.homework.util.JwtUtil;
import com.homework.vo.LoginVO;
import com.homework.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统用户服务实现类
 * <p>
 * 实现用户模块的所有业务逻辑，包括认证、用户管理和个人中心功能。
 * 密码加密使用 Hutool 的 BCrypt 算法，令牌生成使用 JWT。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户登录
     * <p>
     * 处理流程：
     * 1. 根据用户名查询用户，不存在则抛出异常
     * 2. 校验账号状态，禁用则抛出异常
     * 3. 使用 BCrypt 验证密码，不匹配则抛出异常
     * 4. 查询用户角色信息，获取角色标识
     * 5. 生成 JWT Token
     * 6. 构建并返回登录响应对象
     * </p>
     */
    @Override
    public LoginVO login(LoginDTO dto) {
        // 根据用户名查询用户
        SysUser user = sysUserMapper.findByUsername(dto.getUsername());
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }

        // 校验账号状态
        if (Constants.STATUS_DISABLE == user.getStatus()) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }

        // 使用 BCrypt 验证密码
        if (!BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }

        // 查询用户角色信息
        SysRole role = sysRoleMapper.findById(user.getRoleId());
        String roleKey = role != null ? role.getRoleKey() : "";
        String roleName = role != null ? role.getRoleName() : "";

        // 生成 JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), roleKey);

        // 构建用户视图对象
        UserVO userVO = buildUserVO(user, roleName);

        // 构建登录响应对象
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUser(userVO);

        log.info("用户登录成功: {}", user.getUsername());
        return loginVO;
    }

    /**
     * 用户注册
     * <p>
     * 处理流程：
     * 1. 校验用户名唯一性
     * 2. 使用 BCrypt 加密密码
     * 3. 设置默认值（状态为启用）
     * 4. 插入用户记录
     * </p>
     */
    @Override
    public void register(RegisterDTO dto) {
        // 校验用户名是否已存在
        SysUser existUser = sysUserMapper.findByUsername(dto.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 构建用户实体
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setStudentNo(dto.getStudentNo());
        user.setStaffNo(dto.getStaffNo());
        user.setMajor(dto.getMajor());
        user.setRoleId(dto.getRoleId());
        user.setStatus(Constants.STATUS_ENABLE);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());

        sysUserMapper.insert(user);
        log.info("用户注册成功: {}", dto.getUsername());
    }

    /**
     * 获取当前登录用户信息
     * <p>
     * 根据用户ID查询用户详情，并关联查询角色名称，
     * 构建不含敏感信息的用户视图对象返回给前端。
     * </p>
     */
    @Override
    public UserVO getCurrentUser(Long userId) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 查询角色名称
        String roleName = "";
        if (user.getRoleId() != null) {
            SysRole role = sysRoleMapper.findById(user.getRoleId());
            if (role != null) {
                roleName = role.getRoleName();
            }
        }

        return buildUserVO(user, roleName);
    }

    /**
     * 分页查询用户列表
     * <p>
     * 使用 PageHelper 进行物理分页，查询后将实体列表转换为视图对象列表，
     * 并为每个用户关联查询角色名称。
     * </p>
     */
    @Override
    public PageResult<UserVO> getUserList(Integer pageNum, Integer pageSize, String username, String realName, Long roleId) {
        // 设置分页参数（PageHelper 会自动拦截下一次查询并添加分页）
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        // 执行条件查询
        List<SysUser> userList = sysUserMapper.findList(username, realName, roleId);
        PageInfo<SysUser> pageInfo = new PageInfo<>(userList);

        // 将实体列表转换为视图对象列表
        List<UserVO> voList = new ArrayList<>();
        for (SysUser user : userList) {
            String roleName = "";
            if (user.getRoleId() != null) {
                SysRole role = sysRoleMapper.findById(user.getRoleId());
                if (role != null) {
                    roleName = role.getRoleName();
                }
            }
            voList.add(buildUserVO(user, roleName));
        }

        // 构建分页结果
        PageResult<UserVO> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(voList);
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 新增用户（管理员操作）
     * <p>
     * 校验用户名唯一性，使用 BCrypt 加密密码后插入数据库。
     * </p>
     */
    @Override
    public void addUser(UserDTO dto) {
        // 校验用户名是否已存在
        SysUser existUser = sysUserMapper.findByUsername(dto.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 构建用户实体
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRoleId(dto.getRoleId());
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : Constants.STATUS_ENABLE);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());

        sysUserMapper.insert(user);
        log.info("新增用户成功: {}", dto.getUsername());
    }

    /**
     * 更新用户信息（管理员操作）
     * <p>
     * 更新用户基本信息，如果传入了新密码则同时更新密码（BCrypt加密）。
     * </p>
     */
    @Override
    public void updateUser(UserDTO dto) {
        SysUser user = sysUserMapper.findById(dto.getId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 如果修改了用户名，需要校验新用户名的唯一性
        if (dto.getUsername() != null && !dto.getUsername().equals(user.getUsername())) {
            SysUser existUser = sysUserMapper.findByUsername(dto.getUsername());
            if (existUser != null) {
                throw new RuntimeException("用户名已存在");
            }
            user.setUsername(dto.getUsername());
        }

        // 如果提供了新密码，则使用 BCrypt 加密后更新
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        }

        if (dto.getRealName() != null) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getRoleId() != null) {
            user.setRoleId(dto.getRoleId());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        user.setUpdateTime(new Date());

        sysUserMapper.update(user);
        log.info("更新用户成功: id={}", dto.getId());
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(Long id) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        sysUserMapper.deleteById(id);
        log.info("删除用户成功: id={}", id);
    }

    /**
     * 更新个人资料
     * <p>
     * 仅允许用户修改自己的真实姓名、手机号、邮箱，
     * 不允许通过此接口修改用户名、角色等关键信息。
     * </p>
     */
    @Override
    public void updateProfile(Long userId, UserDTO dto) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (dto.getRealName() != null) {
            user.setRealName(dto.getRealName());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        user.setUpdateTime(new Date());

        sysUserMapper.update(user);
        log.info("更新个人资料成功: userId={}", userId);
    }

    /**
     * 修改密码
     * <p>
     * 处理流程：
     * 1. 查询用户信息
     * 2. 使用 BCrypt 验证旧密码
     * 3. 使用 BCrypt 加密新密码
     * 4. 更新密码
     * </p>
     */
    @Override
    public void updatePassword(Long userId, PasswordDTO dto) {
        SysUser user = sysUserMapper.findById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 验证旧密码
        if (!BCrypt.checkpw(dto.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }

        // 加密新密码并更新
        String newPasswordHash = BCrypt.hashpw(dto.getNewPassword());
        sysUserMapper.updatePassword(userId, newPasswordHash);
        log.info("修改密码成功: userId={}", userId);
    }

    /**
     * 更新用户头像
     */
    @Override
    public void updateAvatar(Long userId, String avatar) {
        sysUserMapper.updateAvatar(userId, avatar);
        log.info("更新头像成功: userId={}", userId);
    }

    /**
     * 将用户实体转换为用户视图对象
     * <p>
     * 过滤掉密码等敏感信息，补充角色名称等关联信息。
     * </p>
     *
     * @param user     用户实体
     * @param roleName 角色名称
     * @return 用户视图对象
     */
    private UserVO buildUserVO(SysUser user, String roleName) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setAvatar(user.getAvatar());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setStudentNo(user.getStudentNo());
        vo.setStaffNo(user.getStaffNo());
        vo.setMajor(user.getMajor());
        vo.setRoleId(user.getRoleId());
        vo.setRoleName(roleName);
        if (user.getRoleId() != null) {
            SysRole role = sysRoleMapper.findById(user.getRoleId());
            if (role != null) {
                vo.setRoleKey(role.getRoleKey());
            }
        }
        vo.setStatus(user.getStatus());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }
}
