-- ============================================================
-- 学生作业管理和抄袭检测系统 - 数据库初始化脚本
-- 数据库: homework_system
-- 字符集: utf8mb4
-- ============================================================

-- 创建数据库
DROP DATABASE IF EXISTS `homework_system`;
CREATE DATABASE `homework_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `homework_system`;

-- ============================================================
-- 一、系统管理相关表
-- ============================================================

-- -----------------------------------------------------------
-- 1. 系统角色表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID，主键',
  `role_name`   VARCHAR(50)  NOT NULL                COMMENT '角色名称',
  `role_key`    VARCHAR(50)  NOT NULL                COMMENT '角色标识（唯一）',
  `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1=正常，0=禁用',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

-- -----------------------------------------------------------
-- 2. 系统用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID，主键',
  `username`    VARCHAR(50)  NOT NULL                COMMENT '用户名（唯一，用于登录）',
  `password`    VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt加密存储）',
  `real_name`   VARCHAR(50)  DEFAULT NULL            COMMENT '真实姓名',
  `avatar`      VARCHAR(255) DEFAULT NULL            COMMENT '头像地址',
  `phone`       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号码',
  `email`       VARCHAR(100) DEFAULT NULL            COMMENT '电子邮箱',
  `student_no`  VARCHAR(50)  DEFAULT NULL            COMMENT '学号（学生角色使用）',
  `staff_no`    VARCHAR(50)  DEFAULT NULL            COMMENT '工号（教师角色使用）',
  `major`       VARCHAR(100) DEFAULT NULL            COMMENT '专业',
  `role_id`     BIGINT       DEFAULT NULL            COMMENT '角色ID，关联sys_role表',
  `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1=正常，0=禁用',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- -----------------------------------------------------------
-- 3. 系统菜单表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '菜单ID，主键',
  `menu_name`   VARCHAR(50)  NOT NULL                COMMENT '菜单名称',
  `path`        VARCHAR(200) DEFAULT NULL            COMMENT '路由路径',
  `component`   VARCHAR(200) DEFAULT NULL            COMMENT '前端组件路径',
  `icon`        VARCHAR(50)  DEFAULT NULL            COMMENT '菜单图标',
  `parent_id`   BIGINT       NOT NULL DEFAULT 0      COMMENT '父菜单ID，0表示顶级菜单',
  `sort_order`  INT          NOT NULL DEFAULT 0      COMMENT '排序序号，数值越小越靠前',
  `visible`     TINYINT      NOT NULL DEFAULT 1      COMMENT '是否可见：1=可见，0=隐藏',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单表';

-- -----------------------------------------------------------
-- 4. 角色-菜单关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL                COMMENT '角色ID，关联sys_role表',
  `menu_id` BIGINT NOT NULL                COMMENT '菜单ID，关联sys_menu表',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色与菜单关联表';

-- ============================================================
-- 二、课程管理相关表
-- ============================================================

-- -----------------------------------------------------------
-- 5. 课程表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `course`;
CREATE TABLE `course` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '课程ID，主键',
  `course_name` VARCHAR(100) NOT NULL                COMMENT '课程名称',
  `description` TEXT         DEFAULT NULL            COMMENT '课程描述',
  `semester`    VARCHAR(50)  DEFAULT NULL            COMMENT '学期（如：2025-2026-2）',
  `course_code` VARCHAR(20)  NOT NULL                COMMENT '课程编号（唯一）',
  `teacher_id`  BIGINT       DEFAULT NULL            COMMENT '授课教师ID，关联sys_user表',
  `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1=正常，0=已结课',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_code` (`course_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程信息表';

-- -----------------------------------------------------------
-- 6. 课程-学生关联表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `course_student`;
CREATE TABLE `course_student` (
  `id`         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `course_id`  BIGINT   NOT NULL                COMMENT '课程ID，关联course表',
  `student_id` BIGINT   NOT NULL                COMMENT '学生ID，关联sys_user表',
  `join_time`  DATETIME DEFAULT NULL            COMMENT '加入课程时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_course_student` (`course_id`, `student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程与学生关联表';

-- ============================================================
-- 三、作业管理相关表
-- ============================================================

-- -----------------------------------------------------------
-- 7. 作业表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `assignment`;
CREATE TABLE `assignment` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '作业ID，主键',
  `title`       VARCHAR(200) NOT NULL                COMMENT '作业标题',
  `description` TEXT         DEFAULT NULL            COMMENT '作业描述/要求',
  `course_id`   BIGINT       NOT NULL                COMMENT '所属课程ID，关联course表',
  `file_type`   VARCHAR(20)  NOT NULL                COMMENT '提交文件类型：document/code/image',
  `deadline`    DATETIME     NOT NULL                COMMENT '截止提交时间',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  `update_time` DATETIME     DEFAULT NULL            COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业信息表';

-- -----------------------------------------------------------
-- 8. 作业提交表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `submission`;
CREATE TABLE `submission` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '提交记录ID，主键',
  `assignment_id` BIGINT       NOT NULL                COMMENT '作业ID，关联assignment表',
  `student_id`    BIGINT       NOT NULL                COMMENT '学生ID，关联sys_user表',
  `file_path`     VARCHAR(500) DEFAULT NULL            COMMENT '提交文件存储路径',
  `file_name`     VARCHAR(200) DEFAULT NULL            COMMENT '提交文件原始名称',
  `file_type`     VARCHAR(20)  DEFAULT NULL            COMMENT '文件类型：document/code/image',
  `submit_time`   DATETIME     DEFAULT NULL            COMMENT '提交时间',
  `status`        TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0=已提交，1=已批改，2=迟交',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作业提交记录表';

-- ============================================================
-- 四、成绩管理相关表
-- ============================================================

-- -----------------------------------------------------------
-- 9. 成绩表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `grade`;
CREATE TABLE `grade` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '成绩ID，主键',
  `submission_id` BIGINT       NOT NULL                COMMENT '提交记录ID，关联submission表',
  `score`         DECIMAL(5,2) DEFAULT NULL            COMMENT '分数（0-100）',
  `comment`       TEXT         DEFAULT NULL            COMMENT '教师评语',
  `teacher_id`    BIGINT       DEFAULT NULL            COMMENT '批改教师ID，关联sys_user表',
  `grade_time`    DATETIME     DEFAULT NULL            COMMENT '批改时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩信息表';

-- ============================================================
-- 五、抄袭检测相关表
-- ============================================================

-- -----------------------------------------------------------
-- 10. 检测任务表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `detection_task`;
CREATE TABLE `detection_task` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '检测任务ID，主键',
  `assignment_id` BIGINT       NOT NULL                COMMENT '作业ID，关联assignment表',
  `teacher_id`    BIGINT       DEFAULT NULL            COMMENT '发起教师ID，关联sys_user表',
  `status`        TINYINT      NOT NULL DEFAULT 0      COMMENT '状态：0=待执行，1=执行中，2=已完成，3=失败',
  `threshold`     DECIMAL(5,2) NOT NULL DEFAULT 80.00  COMMENT '相似度阈值（百分比），超过此值判定为抄袭',
  `start_time`    DATETIME     DEFAULT NULL            COMMENT '任务开始时间',
  `end_time`      DATETIME     DEFAULT NULL            COMMENT '任务结束时间',
  `create_time`   DATETIME     DEFAULT NULL            COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抄袭检测任务表';

-- -----------------------------------------------------------
-- 11. 检测结果表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `detection_result`;
CREATE TABLE `detection_result` (
  `id`              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '检测结果ID，主键',
  `task_id`         BIGINT       NOT NULL                COMMENT '检测任务ID，关联detection_task表',
  `submission_id_a` BIGINT       NOT NULL                COMMENT '提交记录A的ID，关联submission表',
  `submission_id_b` BIGINT       NOT NULL                COMMENT '提交记录B的ID，关联submission表',
  `similarity`      DECIMAL(5,2) NOT NULL                COMMENT '相似度（百分比，0-100）',
  `detail`          TEXT         DEFAULT NULL            COMMENT '检测详情（JSON格式存储比对细节）',
  `detect_type`     VARCHAR(20)  NOT NULL                COMMENT '检测类型：document/code/image',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抄袭检测结果表';

-- -----------------------------------------------------------
-- 12. 检测报告表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `detection_report`;
CREATE TABLE `detection_report` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '报告ID，主键',
  `task_id`     BIGINT       NOT NULL                COMMENT '检测任务ID，关联detection_task表',
  `report_path` VARCHAR(500) DEFAULT NULL            COMMENT '报告文件存储路径',
  `create_time` DATETIME     DEFAULT NULL            COMMENT '创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='抄袭检测报告表';

-- ============================================================
-- 六、插入测试数据
-- ============================================================

-- -----------------------------------------------------------
-- 6.1 角色数据
-- -----------------------------------------------------------
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `status`, `create_time`) VALUES
(1, '管理员', 'admin',   1, '2026-01-02 09:00:00'),
(2, '教师',   'teacher', 1, '2026-01-02 09:00:00'),
(3, '学生',   'student', 1, '2026-01-02 09:00:00');

-- -----------------------------------------------------------
-- 6.2 菜单数据
-- -----------------------------------------------------------
-- 顶级菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(1,  '首页',     '/dashboard',  'Dashboard',  'Odometer',     0, 1, 1, '2026-01-02 09:00:00'),
(2,  '系统管理', NULL,          NULL,         'Setting',      0, 2, 1, '2026-01-02 09:00:00'),
(3,  '课程管理', NULL,          NULL,         'Notebook',     0, 3, 1, '2026-01-02 09:00:00'),
(4,  '作业管理', NULL,          NULL,         'Document',     0, 4, 1, '2026-01-02 09:00:00'),
(5,  '成绩管理', NULL,          NULL,         'TrendCharts',  0, 5, 1, '2026-01-02 09:00:00'),
(6,  '抄袭检测', NULL,          NULL,         'Search',       0, 6, 1, '2026-01-02 09:00:00'),
(7,  '个人中心', '/profile',    'Profile',    'Setting',      0, 7, 1, '2026-01-02 09:00:00');

-- 系统管理子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(8,  '用户管理', '/system/user', 'system/User',     'User',       2, 1, 1, '2026-01-02 09:00:00'),
(9,  '角色管理', '/system/role', 'system/Role',     'UserFilled', 2, 2, 1, '2026-01-02 09:00:00'),
(10, '菜单管理', '/system/menu', 'system/Menu',     'Menu',       2, 3, 1, '2026-01-02 09:00:00');

-- 课程管理子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(11, '课程列表', '/course/list', 'course/CourseList', 'Notebook',   3, 1, 1, '2026-01-02 09:00:00'),
(12, '我的课程', '/course/my',   'course/MyCourse',   'Collection', 3, 2, 1, '2026-01-02 09:00:00');

-- 作业管理子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(13, '作业列表', '/assignment/list',   'assignment/AssignmentList', 'Document', 4, 1, 1, '2026-01-02 09:00:00'),
(14, '作业提交', '/assignment/submit', 'assignment/SubmitList',     'Upload',   4, 2, 1, '2026-01-02 09:00:00');

-- 成绩管理子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(15, '成绩列表', '/grade/list',       'grade/GradeList',   'TrendCharts',  5, 1, 1, '2026-01-02 09:00:00'),
(16, '成绩统计', '/grade/statistics', 'grade/Statistics',  'DataAnalysis', 5, 2, 1, '2026-01-02 09:00:00');

-- 抄袭检测子菜单
INSERT INTO `sys_menu` (`id`, `menu_name`, `path`, `component`, `icon`, `parent_id`, `sort_order`, `visible`, `create_time`) VALUES
(17, '检测任务', '/detection/task',   'detection/TaskList',   'Search',  6, 1, 1, '2026-01-02 09:00:00'),
(18, '检测报告', '/detection/report', 'detection/ReportList', 'Tickets', 6, 2, 1, '2026-01-02 09:00:00');

-- -----------------------------------------------------------
-- 6.3 角色-菜单关联数据
-- -----------------------------------------------------------
-- 管理员拥有所有菜单权限（ID 1-18）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),(1,10),
(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18);

-- 教师：首页、课程列表、作业列表、作业提交、成绩列表、成绩统计、检测任务、检测报告、个人中心
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(2,1),(2,3),(2,4),(2,5),(2,6),(2,7),(2,11),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18);

-- 学生：首页、我的课程、作业列表、作业提交、成绩列表、个人中心
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(3,1),(3,3),(3,4),(3,5),(3,7),(3,12),(3,13),(3,14),(3,15);

-- -----------------------------------------------------------
-- 6.4 用户数据（密码均为 123456 的 BCrypt 加密值）
-- -----------------------------------------------------------
-- 管理员
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `avatar`, `phone`, `email`, `student_no`, `staff_no`, `major`, `role_id`, `status`, `create_time`, `update_time`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', NULL, '13800000001', 'admin@school.edu.cn', NULL, NULL, NULL, 1, 1, '2026-01-02 08:30:00', '2026-01-02 08:30:00');

-- 教师（5位）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `avatar`, `phone`, `email`, `student_no`, `staff_no`, `major`, `role_id`, `status`, `create_time`, `update_time`) VALUES
(2,  'teacher1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张明远', NULL, '13900100001', 'zhangmy@school.edu.cn',  NULL, 'T2021001', '计算机科学与技术', 2, 1, '2026-01-05 10:15:00', '2026-01-05 10:15:00'),
(3,  'teacher2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李秀英', NULL, '13900100002', 'lixy@school.edu.cn',    NULL, 'T2021002', '数学与应用数学',   2, 1, '2026-01-06 14:20:00', '2026-01-06 14:20:00'),
(4,  'teacher3', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王建国', NULL, '13900100003', 'wangjg@school.edu.cn',  NULL, 'T2021003', '计算机科学与技术', 2, 1, '2026-01-08 09:45:00', '2026-01-08 09:45:00'),
(5,  'teacher4', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈晓红', NULL, '13900100004', 'chenxh@school.edu.cn',  NULL, 'T2021004', '软件工程',         2, 1, '2026-01-10 11:30:00', '2026-01-10 11:30:00'),
(6,  'teacher5', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '刘德华', NULL, '13900100005', 'liudh@school.edu.cn',   NULL, 'T2021005', '电子信息工程',     2, 1, '2026-01-12 16:00:00', '2026-01-12 16:00:00');

-- 学生（20位）
INSERT INTO `sys_user` (`id`, `username`, `password`, `real_name`, `avatar`, `phone`, `email`, `student_no`, `staff_no`, `major`, `role_id`, `status`, `create_time`, `update_time`) VALUES
(7,  'student1',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵子龙', NULL, '15800200001', 'zhaozl@stu.school.edu.cn',  '2021001', NULL, '计算机科学与技术', 3, 1, '2026-01-15 08:00:00', '2026-01-15 08:00:00'),
(8,  'student2',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '钱雨桐', NULL, '15800200002', 'qianyt@stu.school.edu.cn',  '2021002', NULL, '软件工程',         3, 1, '2026-01-15 08:30:00', '2026-01-15 08:30:00'),
(9,  'student3',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙浩然', NULL, '15800200003', 'sunhr@stu.school.edu.cn',   '2021003', NULL, '计算机科学与技术', 3, 1, '2026-01-15 09:10:00', '2026-01-15 09:10:00'),
(10, 'student4',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李思琪', NULL, '15800200004', 'lisq@stu.school.edu.cn',    '2021004', NULL, '软件工程',         3, 1, '2026-01-16 10:20:00', '2026-01-16 10:20:00'),
(11, 'student5',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周文博', NULL, '15800200005', 'zhouwb@stu.school.edu.cn',  '2021005', NULL, '信息安全',         3, 1, '2026-01-16 11:00:00', '2026-01-16 11:00:00'),
(12, 'student6',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '吴佳欣', NULL, '15800200006', 'wujx@stu.school.edu.cn',    '2021006', NULL, '计算机科学与技术', 3, 1, '2026-01-17 13:45:00', '2026-01-17 13:45:00'),
(13, 'student7',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '郑凯文', NULL, '15800200007', 'zhengkw@stu.school.edu.cn', '2021007', NULL, '软件工程',         3, 1, '2026-01-17 14:30:00', '2026-01-17 14:30:00'),
(14, 'student8',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王诗涵', NULL, '15800200008', 'wangsh@stu.school.edu.cn',  '2021008', NULL, '计算机科学与技术', 3, 1, '2026-01-18 08:20:00', '2026-01-18 08:20:00'),
(15, 'student9',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '冯志强', NULL, '15800200009', 'fengzq@stu.school.edu.cn',  '2021009', NULL, '信息安全',         3, 1, '2026-01-18 09:50:00', '2026-01-18 09:50:00'),
(16, 'student10', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '陈嘉怡', NULL, '15800200010', 'chenjy@stu.school.edu.cn',  '2021010', NULL, '软件工程',         3, 1, '2026-01-20 10:10:00', '2026-01-20 10:10:00'),
(17, 'student11', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '褚明辉', NULL, '15800200011', 'chumh@stu.school.edu.cn',   '2021011', NULL, '计算机科学与技术', 3, 1, '2026-01-20 14:25:00', '2026-01-20 14:25:00'),
(18, 'student12', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '卫雅琳', NULL, '15800200012', 'weiyl@stu.school.edu.cn',   '2021012', NULL, '软件工程',         3, 1, '2026-01-22 08:40:00', '2026-01-22 08:40:00'),
(19, 'student13', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '蒋天宇', NULL, '15800200013', 'jiangty@stu.school.edu.cn', '2021013', NULL, '信息安全',         3, 1, '2026-01-23 09:15:00', '2026-01-23 09:15:00'),
(20, 'student14', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '沈梦瑶', NULL, '15800200014', 'shenmy@stu.school.edu.cn',  '2021014', NULL, '计算机科学与技术', 3, 1, '2026-01-25 11:30:00', '2026-01-25 11:30:00'),
(21, 'student15', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '韩志远', NULL, '15800200015', 'hanzy@stu.school.edu.cn',   '2021015', NULL, '软件工程',         3, 1, '2026-01-28 15:00:00', '2026-01-28 15:00:00'),
(22, 'student16', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '杨晓彤', NULL, '15800200016', 'yangxt@stu.school.edu.cn',  '2021016', NULL, '信息安全',         3, 1, '2026-02-05 08:50:00', '2026-02-05 08:50:00'),
(23, 'student17', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '朱俊杰', NULL, '15800200017', 'zhujj@stu.school.edu.cn',   '2021017', NULL, '计算机科学与技术', 3, 1, '2026-02-06 10:05:00', '2026-02-06 10:05:00'),
(24, 'student18', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '秦雨萱', NULL, '15800200018', 'qinyx@stu.school.edu.cn',   '2021018', NULL, '软件工程',         3, 1, '2026-02-10 13:20:00', '2026-02-10 13:20:00'),
(25, 'student19', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '许浩宇', NULL, '15800200019', 'xuhy@stu.school.edu.cn',    '2021019', NULL, '计算机科学与技术', 3, 1, '2026-02-15 09:30:00', '2026-02-15 09:30:00'),
(26, 'student20', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '何思源', NULL, '15800200020', 'hesy@stu.school.edu.cn',    '2021020', NULL, '信息安全',         3, 1, '2026-02-18 16:40:00', '2026-02-18 16:40:00');

-- -----------------------------------------------------------
-- 6.5 课程数据（5门课程，分属不同教师）
-- -----------------------------------------------------------
INSERT INTO `course` (`id`, `course_name`, `description`, `semester`, `course_code`, `teacher_id`, `status`, `create_time`, `update_time`) VALUES
(1, 'Java程序设计',     '本课程系统讲授Java语言基础、面向对象编程、集合框架、IO流、多线程及网络编程等核心内容。',            '2025-2026-2', 'CS101', 2, 1, '2026-01-10 10:00:00', '2026-01-10 10:00:00'),
(2, '高等数学（下）',    '本课程涵盖多元函数微积分、无穷级数、常微分方程等内容，培养学生的数学思维和计算能力。',              '2025-2026-2', 'MA201', 3, 1, '2026-01-12 14:00:00', '2026-01-12 14:00:00'),
(3, '数据库原理与应用',  '本课程讲授关系数据库理论、SQL语言、数据库设计、事务处理及数据库安全等知识。',                       '2025-2026-2', 'CS202', 4, 1, '2026-01-15 09:30:00', '2026-01-15 09:30:00'),
(4, 'Web前端开发',       '本课程讲授HTML5、CSS3、JavaScript、Vue.js等前端开发技术，培养学生构建现代Web应用的能力。',          '2025-2026-2', 'CS303', 5, 1, '2026-01-18 11:00:00', '2026-01-18 11:00:00'),
(5, '数字图像处理',      '本课程讲授图像增强、图像分割、形态学处理、频域分析等数字图像处理的基本理论与方法。',                 '2025-2026-2', 'CS404', 6, 1, '2026-02-01 08:30:00', '2026-02-01 08:30:00');

-- -----------------------------------------------------------
-- 6.6 课程-学生关联数据（每门课程8-15名学生）
-- -----------------------------------------------------------
-- 课程1: Java程序设计（teacher1 张明远）—— 12名学生
INSERT INTO `course_student` (`course_id`, `student_id`, `join_time`) VALUES
(1, 7,  '2026-01-16 09:00:00'),
(1, 8,  '2026-01-16 09:05:00'),
(1, 9,  '2026-01-16 09:12:00'),
(1, 10, '2026-01-17 10:30:00'),
(1, 11, '2026-01-17 10:45:00'),
(1, 12, '2026-01-18 14:00:00'),
(1, 13, '2026-01-18 14:20:00'),
(1, 14, '2026-01-19 08:30:00'),
(1, 15, '2026-01-19 09:00:00'),
(1, 16, '2026-01-20 11:15:00'),
(1, 17, '2026-01-20 11:30:00'),
(1, 18, '2026-01-22 13:00:00');

-- 课程2: 高等数学（teacher2 李秀英）—— 15名学生
INSERT INTO `course_student` (`course_id`, `student_id`, `join_time`) VALUES
(2, 7,  '2026-01-18 08:00:00'),
(2, 8,  '2026-01-18 08:10:00'),
(2, 9,  '2026-01-18 08:25:00'),
(2, 10, '2026-01-18 09:00:00'),
(2, 11, '2026-01-19 10:00:00'),
(2, 12, '2026-01-19 10:15:00'),
(2, 13, '2026-01-19 10:30:00'),
(2, 14, '2026-01-20 08:00:00'),
(2, 15, '2026-01-20 08:20:00'),
(2, 16, '2026-01-20 09:00:00'),
(2, 17, '2026-01-21 14:00:00'),
(2, 18, '2026-01-22 08:30:00'),
(2, 19, '2026-01-23 10:00:00'),
(2, 20, '2026-01-25 13:00:00'),
(2, 21, '2026-01-28 15:30:00');

-- 课程3: 数据库原理（teacher3 王建国）—— 10名学生
INSERT INTO `course_student` (`course_id`, `student_id`, `join_time`) VALUES
(3, 7,  '2026-01-20 09:00:00'),
(3, 9,  '2026-01-20 09:15:00'),
(3, 11, '2026-01-20 09:30:00'),
(3, 13, '2026-01-21 10:00:00'),
(3, 15, '2026-01-21 10:20:00'),
(3, 17, '2026-01-22 14:00:00'),
(3, 19, '2026-01-23 11:00:00'),
(3, 21, '2026-01-28 16:00:00'),
(3, 22, '2026-02-06 09:00:00'),
(3, 23, '2026-02-07 10:30:00');

-- 课程4: Web前端开发（teacher4 陈晓红）—— 11名学生
INSERT INTO `course_student` (`course_id`, `student_id`, `join_time`) VALUES
(4, 8,  '2026-01-20 10:00:00'),
(4, 10, '2026-01-20 10:20:00'),
(4, 12, '2026-01-21 08:00:00'),
(4, 14, '2026-01-21 08:30:00'),
(4, 16, '2026-01-22 09:00:00'),
(4, 18, '2026-01-23 10:00:00'),
(4, 20, '2026-01-25 14:00:00'),
(4, 22, '2026-02-06 08:30:00'),
(4, 24, '2026-02-10 14:00:00'),
(4, 25, '2026-02-15 10:00:00'),
(4, 26, '2026-02-18 17:00:00');

-- 课程5: 数字图像处理（teacher5 刘德华）—— 8名学生
INSERT INTO `course_student` (`course_id`, `student_id`, `join_time`) VALUES
(5, 7,  '2026-02-03 09:00:00'),
(5, 10, '2026-02-03 09:20:00'),
(5, 13, '2026-02-04 10:00:00'),
(5, 16, '2026-02-05 11:00:00'),
(5, 19, '2026-02-16 08:30:00'),
(5, 22, '2026-02-06 09:30:00'),
(5, 25, '2026-02-16 10:00:00'),
(5, 26, '2026-02-19 08:00:00');

-- -----------------------------------------------------------
-- 6.7 作业数据（15份作业，分布在5门课程中）
-- -----------------------------------------------------------
INSERT INTO `assignment` (`id`, `title`, `description`, `course_id`, `file_type`, `deadline`, `create_time`, `update_time`) VALUES
-- 课程1: Java程序设计（3份作业）
(1,  'Java基础语法练习',           '完成Java基本数据类型、运算符和流程控制的编程练习，提交源代码文件。',                    1, 'code',     '2026-02-20 23:59:00', '2026-02-01 10:00:00', '2026-02-01 10:00:00'),
(2,  '面向对象编程实验',           '设计一个简单的学生管理系统，运用封装、继承、多态等面向对象特性，提交源代码。',            1, 'code',     '2026-03-05 23:59:00', '2026-02-15 09:00:00', '2026-02-15 09:00:00'),
(3,  'Java集合框架实验报告',       '完成ArrayList、HashMap等集合类的使用实验，撰写实验报告并提交。',                         1, 'document', '2026-03-20 23:59:00', '2026-03-01 08:30:00', '2026-03-01 08:30:00'),

-- 课程2: 高等数学（3份作业）
(4,  '多元函数微分学作业',         '完成教材第八章课后习题1-20题，拍照或扫描提交。',                                        2, 'image',    '2026-02-25 23:59:00', '2026-02-05 14:00:00', '2026-02-05 14:00:00'),
(5,  '重积分计算练习',             '完成二重积分和三重积分的计算练习，共15道题，拍照提交。',                                  2, 'image',    '2026-03-10 23:59:00', '2026-02-20 10:30:00', '2026-02-20 10:30:00'),
(6,  '无穷级数专题作业',           '完成级数收敛性判定及幂级数展开的相关习题，撰写解题过程文档提交。',                        2, 'document', '2026-03-25 23:59:00', '2026-03-05 09:00:00', '2026-03-05 09:00:00'),

-- 课程3: 数据库原理（3份作业）
(7,  'SQL基础查询练习',            '在给定的数据库上完成20条SQL查询语句的编写，提交SQL文件。',                               3, 'code',     '2026-02-28 23:59:00', '2026-02-10 11:00:00', '2026-02-10 11:00:00'),
(8,  '数据库设计ER图作业',         '为一个在线图书馆系统设计ER图，提交设计文档。',                                            3, 'document', '2026-03-15 23:59:00', '2026-02-25 14:30:00', '2026-02-25 14:30:00'),
(9,  '事务与并发控制实验',         '完成数据库事务隔离级别的实验，记录实验过程并提交实验报告。',                              3, 'document', '2026-04-01 23:59:00', '2026-03-10 09:00:00', '2026-03-10 09:00:00'),

-- 课程4: Web前端开发（3份作业）
(10, 'HTML+CSS页面布局',           '使用HTML5和CSS3完成一个响应式个人主页的开发，提交源代码。',                               4, 'code',     '2026-02-22 23:59:00', '2026-02-03 10:00:00', '2026-02-03 10:00:00'),
(11, 'JavaScript DOM操作',         '完成一个待办事项列表应用，实现增删改查功能，提交源代码。',                                4, 'code',     '2026-03-08 23:59:00', '2026-02-18 15:00:00', '2026-02-18 15:00:00'),
(12, 'Vue.js组件开发实验',         '使用Vue.js开发一个包含至少3个组件的单页应用，提交项目源代码。',                           4, 'code',     '2026-03-28 23:59:00', '2026-03-08 09:30:00', '2026-03-08 09:30:00'),

-- 课程5: 数字图像处理（3份作业）
(13, '图像灰度变换实验',           '使用Python/OpenCV完成图像灰度变换实验，包括直方图均衡化，提交代码和实验报告。',           5, 'code',     '2026-03-01 23:59:00', '2026-02-10 08:00:00', '2026-02-10 08:00:00'),
(14, '图像空间滤波实验',           '实现均值滤波、中值滤波和高斯滤波，对比不同滤波效果，提交实验截图和报告。',                5, 'image',    '2026-03-15 23:59:00', '2026-02-25 10:00:00', '2026-02-25 10:00:00'),
(15, '图像分割算法实现',           '实现阈值分割和边缘检测算法，提交代码文件和结果分析文档。',                                5, 'document', '2026-04-05 23:59:00', '2026-03-12 14:00:00', '2026-03-12 14:00:00');

-- -----------------------------------------------------------
-- 6.8 作业提交数据（40+条提交记录）
-- -----------------------------------------------------------
INSERT INTO `submission` (`id`, `assignment_id`, `student_id`, `file_path`, `file_name`, `file_type`, `submit_time`, `status`) VALUES
-- 作业1: Java基础语法练习（deadline: 2026-02-20）
(1,  1, 7,  '/uploads/submissions/1/7/JavaBasic.java',       'JavaBasic.java',       'code',     '2026-02-18 20:30:00', 1),
(2,  1, 8,  '/uploads/submissions/1/8/JavaBasic.java',       'JavaBasic.java',       'code',     '2026-02-19 14:15:00', 1),
(3,  1, 9,  '/uploads/submissions/1/9/JavaBasic.java',       'JavaBasic.java',       'code',     '2026-02-20 22:50:00', 0),
(4,  1, 10, '/uploads/submissions/1/10/JavaBasic.java',      'JavaBasic.java',       'code',     '2026-02-21 08:30:00', 2),
(5,  1, 11, '/uploads/submissions/1/11/JavaBasic.java',      'JavaBasic.java',       'code',     '2026-02-19 16:40:00', 1),
(6,  1, 12, '/uploads/submissions/1/12/JavaBasic.java',      'JavaBasic.java',       'code',     '2026-02-20 18:20:00', 1),

-- 作业2: 面向对象编程实验（deadline: 2026-03-05）
(7,  2, 7,  '/uploads/submissions/2/7/OOP_Project.zip',      'OOP_Project.zip',      'code',     '2026-03-03 21:00:00', 1),
(8,  2, 8,  '/uploads/submissions/2/8/OOP_Project.zip',      'OOP_Project.zip',      'code',     '2026-03-04 10:30:00', 1),
(9,  2, 9,  '/uploads/submissions/2/9/OOP_Project.zip',      'OOP_Project.zip',      'code',     '2026-03-05 23:45:00', 0),
(10, 2, 11, '/uploads/submissions/2/11/OOP_Project.zip',     'OOP_Project.zip',      'code',     '2026-03-04 15:20:00', 1),
(11, 2, 13, '/uploads/submissions/2/13/OOP_Project.zip',     'OOP_Project.zip',      'code',     '2026-03-06 09:00:00', 2),

-- 作业3: Java集合框架实验报告（deadline: 2026-03-20）
(12, 3, 7,  '/uploads/submissions/3/7/CollectionReport.docx','CollectionReport.docx','document', '2026-03-18 17:30:00', 0),
(13, 3, 8,  '/uploads/submissions/3/8/CollectionReport.docx','CollectionReport.docx','document', '2026-03-19 20:00:00', 0),
(14, 3, 10, '/uploads/submissions/3/10/CollectionReport.docx','CollectionReport.docx','document','2026-03-17 11:00:00', 0),

-- 作业4: 多元函数微分学作业（deadline: 2026-02-25）
(15, 4, 7,  '/uploads/submissions/4/7/calculus_hw.jpg',      'calculus_hw.jpg',      'image',    '2026-02-23 19:00:00', 1),
(16, 4, 8,  '/uploads/submissions/4/8/calculus_hw.jpg',      'calculus_hw.jpg',      'image',    '2026-02-24 21:30:00', 1),
(17, 4, 9,  '/uploads/submissions/4/9/calculus_hw.jpg',      'calculus_hw.jpg',      'image',    '2026-02-24 16:00:00', 1),
(18, 4, 10, '/uploads/submissions/4/10/calculus_hw.jpg',     'calculus_hw.jpg',      'image',    '2026-02-26 10:00:00', 2),
(19, 4, 11, '/uploads/submissions/4/11/calculus_hw.jpg',     'calculus_hw.jpg',      'image',    '2026-02-25 08:30:00', 1),

-- 作业5: 重积分计算练习（deadline: 2026-03-10）
(20, 5, 7,  '/uploads/submissions/5/7/integral_hw.jpg',      'integral_hw.jpg',      'image',    '2026-03-08 22:00:00', 0),
(21, 5, 9,  '/uploads/submissions/5/9/integral_hw.jpg',      'integral_hw.jpg',      'image',    '2026-03-09 18:30:00', 0),
(22, 5, 12, '/uploads/submissions/5/12/integral_hw.jpg',     'integral_hw.jpg',      'image',    '2026-03-10 23:00:00', 0),

-- 作业7: SQL基础查询练习（deadline: 2026-02-28）
(23, 7, 7,  '/uploads/submissions/7/7/sql_queries.sql',      'sql_queries.sql',      'code',     '2026-02-26 15:00:00', 1),
(24, 7, 9,  '/uploads/submissions/7/9/sql_queries.sql',      'sql_queries.sql',      'code',     '2026-02-27 20:30:00', 1),
(25, 7, 11, '/uploads/submissions/7/11/sql_queries.sql',     'sql_queries.sql',      'code',     '2026-02-28 22:00:00', 1),
(26, 7, 13, '/uploads/submissions/7/13/sql_queries.sql',     'sql_queries.sql',      'code',     '2026-02-27 10:15:00', 1),
(27, 7, 15, '/uploads/submissions/7/15/sql_queries.sql',     'sql_queries.sql',      'code',     '2026-03-01 09:00:00', 2),

-- 作业8: 数据库设计ER图作业（deadline: 2026-03-15）
(28, 8, 7,  '/uploads/submissions/8/7/ER_Design.docx',       'ER_Design.docx',       'document', '2026-03-13 16:00:00', 0),
(29, 8, 9,  '/uploads/submissions/8/9/ER_Design.docx',       'ER_Design.docx',       'document', '2026-03-14 21:00:00', 0),
(30, 8, 11, '/uploads/submissions/8/11/ER_Design.docx',      'ER_Design.docx',       'document', '2026-03-15 18:30:00', 0),

-- 作业10: HTML+CSS页面布局（deadline: 2026-02-22）
(31, 10, 8,  '/uploads/submissions/10/8/portfolio.zip',      'portfolio.zip',        'code',     '2026-02-20 14:00:00', 1),
(32, 10, 10, '/uploads/submissions/10/10/portfolio.zip',     'portfolio.zip',        'code',     '2026-02-21 19:30:00', 1),
(33, 10, 12, '/uploads/submissions/10/12/portfolio.zip',     'portfolio.zip',        'code',     '2026-02-22 23:50:00', 1),
(34, 10, 14, '/uploads/submissions/10/14/portfolio.zip',     'portfolio.zip',        'code',     '2026-02-23 10:00:00', 2),
(35, 10, 16, '/uploads/submissions/10/16/portfolio.zip',     'portfolio.zip',        'code',     '2026-02-21 16:45:00', 1),

-- 作业11: JavaScript DOM操作（deadline: 2026-03-08）
(36, 11, 8,  '/uploads/submissions/11/8/todo_app.zip',       'todo_app.zip',         'code',     '2026-03-06 20:00:00', 0),
(37, 11, 10, '/uploads/submissions/11/10/todo_app.zip',      'todo_app.zip',         'code',     '2026-03-07 22:30:00', 0),
(38, 11, 14, '/uploads/submissions/11/14/todo_app.zip',      'todo_app.zip',         'code',     '2026-03-08 23:55:00', 0),

-- 作业13: 图像灰度变换实验（deadline: 2026-03-01）
(39, 13, 7,  '/uploads/submissions/13/7/gray_transform.py',  'gray_transform.py',    'code',     '2026-02-27 21:00:00', 1),
(40, 13, 10, '/uploads/submissions/13/10/gray_transform.py', 'gray_transform.py',    'code',     '2026-02-28 15:30:00', 1),
(41, 13, 13, '/uploads/submissions/13/13/gray_transform.py', 'gray_transform.py',    'code',     '2026-03-01 22:00:00', 0),
(42, 13, 16, '/uploads/submissions/13/16/gray_transform.py', 'gray_transform.py',    'code',     '2026-03-02 08:00:00', 2),

-- 作业14: 图像空间滤波实验（deadline: 2026-03-15）
(43, 14, 7,  '/uploads/submissions/14/7/filter_result.png',  'filter_result.png',    'image',    '2026-03-13 17:00:00', 0),
(44, 14, 10, '/uploads/submissions/14/10/filter_result.png', 'filter_result.png',    'image',    '2026-03-14 20:30:00', 0),
(45, 14, 22, '/uploads/submissions/14/22/filter_result.png', 'filter_result.png',    'image',    '2026-03-15 11:00:00', 0);

-- -----------------------------------------------------------
-- 6.9 成绩数据（25+条批改记录）
-- -----------------------------------------------------------
INSERT INTO `grade` (`id`, `submission_id`, `score`, `comment`, `teacher_id`, `grade_time`) VALUES
-- 作业1的成绩（teacher1 张明远批改）
(1,  1,  92.50, '代码规范，逻辑清晰，变量命名合理。',                                     2, '2026-02-22 10:00:00'),
(2,  2,  88.00, '基本功扎实，部分循环结构可以优化。',                                       2, '2026-02-22 10:30:00'),
(3,  5,  95.00, '非常优秀，代码结构清晰，注释完整。',                                       2, '2026-02-22 11:00:00'),
(4,  6,  78.50, '基本完成要求，但异常处理部分有遗漏。',                                     2, '2026-02-22 11:30:00'),

-- 作业2的成绩（teacher1 张明远批改）
(5,  7,  90.00, '面向对象设计合理，类之间的关系处理得当。',                                 2, '2026-03-08 09:00:00'),
(6,  8,  85.50, '封装做得好，但多态的应用场景可以再丰富。',                                 2, '2026-03-08 09:30:00'),
(7,  10, 91.00, '代码质量高，设计模式运用恰当。',                                           2, '2026-03-08 10:00:00'),

-- 作业4的成绩（teacher2 李秀英批改）
(8,  15, 87.00, '计算过程完整，答案正确，书写工整。',                                       3, '2026-02-27 14:00:00'),
(9,  16, 82.00, '大部分题目正确，第15题的偏导数计算有误。',                                 3, '2026-02-27 14:30:00'),
(10, 17, 93.00, '解题思路清晰，步骤规范，全部正确。',                                       3, '2026-02-27 15:00:00'),
(11, 19, 76.50, '基本方法掌握，但链式法则的应用还需加强。',                                 3, '2026-02-27 15:30:00'),

-- 作业7的成绩（teacher3 王建国批改）
(12, 23, 94.00, 'SQL语句编写规范，查询效率高，善用索引。',                                  4, '2026-03-03 10:00:00'),
(13, 24, 86.00, '基本查询掌握良好，子查询部分可以优化。',                                   4, '2026-03-03 10:30:00'),
(14, 25, 79.00, '完成了大部分查询，连接查询的使用还需练习。',                               4, '2026-03-03 11:00:00'),
(15, 26, 88.50, '查询语句简洁高效，GROUP BY的使用很熟练。',                                 4, '2026-03-03 11:30:00'),

-- 作业10的成绩（teacher4 陈晓红批改）
(16, 31, 91.00, '页面布局美观，响应式设计完善，CSS运用熟练。',                              5, '2026-02-24 14:00:00'),
(17, 32, 84.00, '整体布局合理，但移动端适配还有改进空间。',                                 5, '2026-02-24 14:30:00'),
(18, 33, 72.50, '基本结构完成，但CSS样式较为简单，缺少动画效果。',                          5, '2026-02-24 15:00:00'),
(19, 35, 89.00, 'Flexbox布局运用自如，色彩搭配协调。',                                      5, '2026-02-24 15:30:00'),

-- 作业13的成绩（teacher5 刘德华批改）
(20, 39, 96.00, '实验完成度高，代码优雅，直方图均衡化效果显著。',                           6, '2026-03-04 09:00:00'),
(21, 40, 83.00, '基本实验完成，但对比度拉伸的参数选择可以优化。',                           6, '2026-03-04 09:30:00'),

-- 补充更多成绩
(22, 4,  65.00, '迟交扣分，代码基本正确但缺少注释。',                                       2, '2026-02-23 09:00:00'),
(23, 11, 58.00, '迟交扣分，面向对象设计有待改进。',                                          2, '2026-03-09 10:00:00'),
(24, 18, 60.00, '迟交扣分，计算过程不够完整。',                                              3, '2026-02-28 09:00:00'),
(25, 27, 55.00, '迟交扣分，部分SQL语句存在语法错误。',                                       4, '2026-03-04 09:00:00'),
(26, 34, 68.00, '迟交扣分，页面布局基本完成但缺少响应式设计。',                              5, '2026-02-25 10:00:00'),
(27, 42, 62.00, '迟交扣分，实验报告格式不规范。',                                            6, '2026-03-05 10:00:00');

-- -----------------------------------------------------------
-- 6.10 检测任务数据（5个检测任务）
-- -----------------------------------------------------------
INSERT INTO `detection_task` (`id`, `assignment_id`, `teacher_id`, `status`, `threshold`, `start_time`, `end_time`, `create_time`) VALUES
(1, 1,  2, 2, 80.00, '2026-02-23 10:00:00', '2026-02-23 10:05:32', '2026-02-23 09:55:00'),
(2, 2,  2, 2, 75.00, '2026-03-09 14:00:00', '2026-03-09 14:08:15', '2026-03-09 13:50:00'),
(3, 7,  4, 2, 80.00, '2026-03-04 15:00:00', '2026-03-04 15:03:47', '2026-03-04 14:55:00'),
(4, 10, 5, 1, 85.00, '2026-02-25 11:00:00', NULL,                  '2026-02-25 10:50:00'),
(5, 13, 6, 0, 80.00, NULL,                  NULL,                  '2026-03-05 16:00:00');

-- -----------------------------------------------------------
-- 6.11 检测结果数据（15+条检测结果）
-- -----------------------------------------------------------
INSERT INTO `detection_result` (`id`, `task_id`, `submission_id_a`, `submission_id_b`, `similarity`, `detail`, `detect_type`) VALUES
-- 任务1: Java基础语法练习的检测结果
(1,  1, 1, 2,  35.20, '{"matched_lines": 12, "total_lines_a": 85, "total_lines_b": 90, "matched_blocks": [{"start_a":5,"end_a":12,"start_b":8,"end_b":15}]}', 'code'),
(2,  1, 1, 5,  22.10, '{"matched_lines": 8, "total_lines_a": 85, "total_lines_b": 78, "matched_blocks": [{"start_a":20,"end_a":25,"start_b":18,"end_b":23}]}', 'code'),
(3,  1, 2, 5,  18.50, '{"matched_lines": 6, "total_lines_a": 90, "total_lines_b": 78, "matched_blocks": []}', 'code'),
(4,  1, 1, 6,  87.30, '{"matched_lines": 72, "total_lines_a": 85, "total_lines_b": 83, "matched_blocks": [{"start_a":1,"end_a":70,"start_b":3,"end_b":72}]}', 'code'),
(5,  1, 2, 6,  42.60, '{"matched_lines": 18, "total_lines_a": 90, "total_lines_b": 83, "matched_blocks": [{"start_a":30,"end_a":42,"start_b":28,"end_b":40}]}', 'code'),

-- 任务2: 面向对象编程实验的检测结果
(6,  2, 7,  8,  28.40, '{"matched_lines": 15, "total_lines_a": 120, "total_lines_b": 115, "matched_blocks": [{"start_a":10,"end_a":20,"start_b":12,"end_b":22}]}', 'code'),
(7,  2, 7,  10, 15.80, '{"matched_lines": 9, "total_lines_a": 120, "total_lines_b": 130, "matched_blocks": []}', 'code'),
(8,  2, 8,  10, 91.50, '{"matched_lines": 105, "total_lines_a": 115, "total_lines_b": 130, "matched_blocks": [{"start_a":1,"end_a":100,"start_b":5,"end_b":105}]}', 'code'),
(9,  2, 7,  11, 33.20, '{"matched_lines": 20, "total_lines_a": 120, "total_lines_b": 95, "matched_blocks": [{"start_a":50,"end_a":65,"start_b":40,"end_b":55}]}', 'code'),

-- 任务3: SQL基础查询练习的检测结果
(10, 3, 23, 24, 45.00, '{"matched_queries": 9, "total_queries": 20, "matched_blocks": [{"query_ids": [1,3,5,7,9,11,13,15,17]}]}', 'code'),
(11, 3, 23, 25, 30.00, '{"matched_queries": 6, "total_queries": 20, "matched_blocks": [{"query_ids": [2,4,8,12,16,18]}]}', 'code'),
(12, 3, 23, 26, 85.00, '{"matched_queries": 17, "total_queries": 20, "matched_blocks": [{"query_ids": [1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17]}]}', 'code'),
(13, 3, 24, 25, 20.00, '{"matched_queries": 4, "total_queries": 20, "matched_blocks": [{"query_ids": [1,5,10,15]}]}', 'code'),
(14, 3, 24, 26, 52.30, '{"matched_queries": 10, "total_queries": 20, "matched_blocks": [{"query_ids": [1,3,5,7,9,11,13,15,17,19]}]}', 'code'),
(15, 3, 25, 26, 38.00, '{"matched_queries": 7, "total_queries": 20, "matched_blocks": [{"query_ids": [2,4,6,8,10,14,18]}]}', 'code'),

-- 补充更多检测结果
(16, 1, 3, 6,  12.00, '{"matched_lines": 4, "total_lines_a": 70, "total_lines_b": 83, "matched_blocks": []}', 'code'),
(17, 2, 8,  11, 25.60, '{"matched_lines": 14, "total_lines_a": 115, "total_lines_b": 95, "matched_blocks": [{"start_a":60,"end_a":70,"start_b":45,"end_b":55}]}', 'code');

-- -----------------------------------------------------------
-- 6.12 检测报告数据（3份报告）
-- -----------------------------------------------------------
INSERT INTO `detection_report` (`id`, `task_id`, `report_path`, `create_time`) VALUES
(1, 1, '/uploads/reports/task_1_report_20260223.pdf', '2026-02-23 10:06:00'),
(2, 2, '/uploads/reports/task_2_report_20260309.pdf', '2026-03-09 14:09:00'),
(3, 3, '/uploads/reports/task_3_report_20260304.pdf', '2026-03-04 15:04:00');
