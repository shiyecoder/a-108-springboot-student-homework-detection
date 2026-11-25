package com.homework.service;

import com.homework.vo.StatisticsVO;

import java.util.List;
import java.util.Map;

/**
 * 系统统计服务接口
 * <p>
 * 定义系统首页仪表盘和数据分析所需的所有统计操作，包括：
 * - 系统概览统计：用户数、课程数、作业数、提交数、检测任务数
 * - 用户角色分布：管理员、教师、学生的数量分布
 * - 课程学生数量：每个课程的选课学生人数
 * - 提交趋势：最近N天每日提交数量变化趋势
 * - 成绩分布：各分数段的人数分布
 * - 检测状态分布：各状态的检测任务数量
 * - 最近作业：最新发布的作业列表
 * - 检测概览：检测任务总数、完成数、平均相似度
 * </p>
 * <p>
 * 这些统计数据主要用于前端仪表盘的图表展示，
 * 帮助管理员和教师快速了解系统运行状况和教学数据。
 * </p>
 *
 * @author homework
 */
public interface StatisticsService {

    /**
     * 获取系统概览统计数据
     * <p>
     * 统计系统中各类数据的总量，用于首页仪表盘的数字卡片展示。
     * 包括：用户总数、教师数量、学生数量、课程数量、作业数量、提交数量、检测任务数量。
     * </p>
     *
     * @return 系统概览统计数据对象
     */
    StatisticsVO getOverviewStats();

    /**
     * 获取用户角色分布数据
     * <p>
     * 统计各角色（管理员、教师、学生）的用户数量，
     * 用于前端饼图或环形图展示用户角色构成。
     * </p>
     * <p>
     * 返回格式：[{name:"管理员", value:1}, {name:"教师", value:5}, {name:"学生", value:20}]
     * </p>
     *
     * @return 角色分布列表，每项包含 name（角色名称）和 value（数量）
     */
    List<Map<String, Object>> getUserRoleDistribution();

    /**
     * 获取课程学生数量统计
     * <p>
     * 统计每个课程的选课学生人数，用于前端柱状图展示各课程的学生规模。
     * </p>
     * <p>
     * 返回格式：[{name:"Java程序设计", value:30}, {name:"数据结构", value:25}]
     * </p>
     *
     * @return 课程学生数量列表，每项包含 name（课程名称）和 value（学生数量）
     */
    List<Map<String, Object>> getCourseStudentCount();

    /**
     * 获取提交趋势数据
     * <p>
     * 统计最近N天内每天的作业提交数量，用于前端折线图展示提交量变化趋势。
     * 日期范围为当前日期往前推N天。
     * </p>
     * <p>
     * 返回格式：[{date:"2026-03-20", count:5}, {date:"2026-03-21", count:8}]
     * </p>
     *
     * @param days 统计天数（如 30 表示最近30天）
     * @return 每日提交数量列表，每项包含 date（日期）和 count（提交数量）
     */
    List<Map<String, Object>> getSubmissionTrend(int days);

    /**
     * 获取成绩分数段分布
     * <p>
     * 按分数段统计人数，分数段划分为：0-59、60-69、70-79、80-89、90-100。
     * 如果指定了作业ID，则只统计该作业的成绩；否则统计所有作业的成绩。
     * 用于前端柱状图或饼图展示成绩分布情况。
     * </p>
     *
     * @param assignmentId 作业ID（可选，为 null 时统计全部作业）
     * @return 分数段分布列表
     */
    List<Map<String, Object>> getGradeDistribution(Long assignmentId);

    /**
     * 获取检测任务状态分布
     * <p>
     * 统计各状态（待执行、执行中、已完成、失败）的检测任务数量，
     * 用于前端饼图展示检测任务的执行状况。
     * </p>
     *
     * @return 检测状态分布列表，每项包含 name（状态名称）和 value（数量）
     */
    List<Map<String, Object>> getDetectionStatusDistribution();

    /**
     * 获取最近发布的作业列表
     * <p>
     * 查询最近发布的N个作业，包含课程名称信息，
     * 用于首页仪表盘展示最新动态。
     * </p>
     *
     * @param limit 返回的作业数量上限
     * @return 最近作业列表
     */
    List<Map<String, Object>> getRecentAssignments(int limit);

    /**
     * 获取检测概览数据
     * <p>
     * 统计检测任务的总体情况，包括：
     * - totalTasks: 检测任务总数
     * - completedTasks: 已完成的任务数
     * - avgSimilarity: 所有检测结果的平均相似度
     * </p>
     *
     * @return 检测概览数据
     */
    Map<String, Object> getDetectionOverview();

    /** 获取学生成绩趋势 */
    List<Map<String, Object>> getGradeTrend(Long courseId, Long studentId);

    /** 获取教师概览统计（课程数、作业数、提交数、待批改数） */
    Map<String, Object> getTeacherOverview(Long teacherId);

    /** 获取学生概览统计（选课数、待提交作业数、已提交数、平均分） */
    Map<String, Object> getStudentOverview(Long studentId);
}
