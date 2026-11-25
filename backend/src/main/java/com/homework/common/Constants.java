package com.homework.common;

/**
 * 系统全局常量定义类
 * <p>
 * 集中管理系统中使用的所有常量值，避免在代码中出现魔法值（硬编码的字符串和数字）。
 * 包括角色标识、作业提交状态、抄袭检测状态、通用状态码等。
 * 修改常量值时只需在此处修改，所有引用处自动生效。
 * </p>
 *
 * @author homework
 */
public class Constants {

    // ==================== 用户角色标识 ====================

    /** 管理员角色标识 */
    public static final String ROLE_ADMIN = "admin";

    /** 教师角色标识 */
    public static final String ROLE_TEACHER = "teacher";

    /** 学生角色标识 */
    public static final String ROLE_STUDENT = "student";

    // ==================== 作业提交状态 ====================

    /** 未提交：学生尚未提交作业 */
    public static final int SUBMISSION_NOT_SUBMITTED = 0;

    /** 已提交：学生已提交作业，等待批改 */
    public static final int SUBMISSION_SUBMITTED = 1;

    /** 已批改：教师已完成批改 */
    public static final int SUBMISSION_GRADED = 2;

    /** 已退回：教师退回作业，要求学生重新提交 */
    public static final int SUBMISSION_RETURNED = 3;

    // ==================== 抄袭检测状态 ====================

    /** 未检测：尚未进行抄袭检测 */
    public static final int DETECTION_NOT_CHECKED = 0;

    /** 检测中：正在进行抄袭检测分析 */
    public static final int DETECTION_CHECKING = 1;

    /** 检测完成：抄袭检测已完成，可查看结果 */
    public static final int DETECTION_COMPLETED = 2;

    /** 检测失败：抄袭检测过程中出现错误 */
    public static final int DETECTION_FAILED = 3;

    // ==================== 通用状态 ====================

    /** 启用状态 */
    public static final int STATUS_ENABLE = 1;

    /** 禁用状态 */
    public static final int STATUS_DISABLE = 0;

    // ==================== 请求属性键名 ====================

    /** 请求中存储的用户 ID 属性键名（由登录拦截器设置） */
    public static final String REQUEST_USER_ID = "userId";

    /** 请求中存储的角色标识属性键名（由登录拦截器设置） */
    public static final String REQUEST_ROLE_KEY = "roleKey";

    // ==================== 默认值 ====================

    /** 默认密码（用于管理员重置密码） */
    public static final String DEFAULT_PASSWORD = "123456";

    /** 默认分页页码 */
    public static final int DEFAULT_PAGE_NUM = 1;

    /** 默认每页条数 */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * 私有构造方法，防止实例化工具类
     */
    private Constants() {
    }
}
