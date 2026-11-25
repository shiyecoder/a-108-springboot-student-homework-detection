package com.homework.controller;

import com.homework.common.Result;
import com.homework.service.StatisticsService;
import com.homework.vo.StatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 系统统计控制器
 * <p>
 * 处理系统统计和数据分析相关的所有 HTTP 请求，为前端仪表盘提供数据支撑。
 * 包括以下统计维度：
 * - 系统概览：用户数、课程数、作业数、提交数、检测任务数
 * - 用户角色分布：管理员、教师、学生的数量占比
 * - 课程学生数量：各课程的选课人数
 * - 提交趋势：最近N天的每日提交量变化
 * - 成绩分布：各分数段的人数分布
 * - 检测状态分布：各状态的检测任务数量
 * - 最近作业：最新发布的作业列表
 * - 检测概览：检测任务总数、完成数、平均相似度
 * </p>
 * <p>
 * 接口路径前缀：/api/statistics
 * 所有接口需要登录认证（通过 LoginInterceptor 拦截器校验 Token）
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取系统概览统计数据
     * <p>
     * 返回系统中各类数据的总量，用于首页仪表盘的数字卡片展示。
     * 包括用户总数、教师数量、学生数量、课程数量、作业数量、提交数量、检测任务数量。
     * </p>
     *
     * @return 系统概览统计数据
     */
    @GetMapping("/overview")
    public Result<StatisticsVO> getOverviewStats() {
        StatisticsVO stats = statisticsService.getOverviewStats();
        return Result.success(stats);
    }

    /**
     * 获取用户角色分布数据
     * <p>
     * 返回各角色的用户数量，用于前端饼图或环形图展示。
     * 格式：[{name:"管理员", value:1}, {name:"教师", value:5}, {name:"学生", value:20}]
     * </p>
     *
     * @return 用户角色分布列表
     */
    @GetMapping("/userDistribution")
    public Result<List<Map<String, Object>>> getUserRoleDistribution() {
        List<Map<String, Object>> distribution = statisticsService.getUserRoleDistribution();
        return Result.success(distribution);
    }

    /**
     * 获取课程学生数量统计
     * <p>
     * 返回每个课程的选课学生人数，用于前端柱状图展示。
     * 格式：[{name:"Java程序设计", value:30}, {name:"数据结构", value:25}]
     * </p>
     *
     * @return 课程学生数量列表
     */
    @GetMapping("/courseStudentCount")
    public Result<List<Map<String, Object>>> getCourseStudentCount() {
        List<Map<String, Object>> data = statisticsService.getCourseStudentCount();
        return Result.success(data);
    }

    /**
     * 获取提交趋势数据
     * <p>
     * 返回最近N天内每天的作业提交数量，用于前端折线图展示提交量变化趋势。
     * 默认统计最近30天的数据。
     * 格式：[{date:"2026-03-20", count:5}, {date:"2026-03-21", count:8}]
     * </p>
     *
     * @param days 统计天数（可选，默认30天）
     * @return 每日提交数量列表
     */
    @GetMapping("/submissionTrend")
    public Result<List<Map<String, Object>>> getSubmissionTrend(
            @RequestParam(required = false, defaultValue = "30") int days) {
        List<Map<String, Object>> trend = statisticsService.getSubmissionTrend(days);
        return Result.success(trend);
    }

    /**
     * 获取成绩分数段分布
     * <p>
     * 返回各分数段的人数分布，用于前端柱状图或饼图展示。
     * 分数段划分：0-59（不及格）、60-69、70-79、80-89、90-100。
     * 如果指定了作业ID，则只统计该作业的成绩；否则统计所有作业的成绩。
     * </p>
     *
     * @param assignmentId 作业ID（可选，不传则统计全部作业）
     * @return 分数段分布列表
     */
    @GetMapping("/gradeDistribution")
    public Result<List<Map<String, Object>>> getGradeDistribution(
            @RequestParam(required = false) Long assignmentId) {
        List<Map<String, Object>> distribution = statisticsService.getGradeDistribution(assignmentId);
        return Result.success(distribution);
    }

    /**
     * 获取检测任务状态分布
     * <p>
     * 返回各状态的检测任务数量，用于前端饼图展示。
     * 状态包括：待执行、执行中、已完成、失败。
     * </p>
     *
     * @return 检测状态分布列表
     */
    @GetMapping("/detectionStatus")
    public Result<List<Map<String, Object>>> getDetectionStatusDistribution() {
        List<Map<String, Object>> distribution = statisticsService.getDetectionStatusDistribution();
        return Result.success(distribution);
    }

    /**
     * 获取最近发布的作业列表
     * <p>
     * 返回最近发布的N个作业，包含课程名称信息，用于首页仪表盘展示最新动态。
     * 默认返回最近10个作业。
     * </p>
     *
     * @param limit 返回数量上限（可选，默认10）
     * @return 最近作业列表
     */
    @GetMapping("/recentAssignments")
    public Result<List<Map<String, Object>>> getRecentAssignments(
            @RequestParam(required = false, defaultValue = "10") int limit) {
        List<Map<String, Object>> assignments = statisticsService.getRecentAssignments(limit);
        return Result.success(assignments);
    }

    /**
     * 获取检测概览数据
     * <p>
     * 返回检测任务的总体统计信息，包括：
     * - totalTasks：检测任务总数
     * - completedTasks：已完成的任务数
     * - avgSimilarity：所有检测结果的平均相似度
     * </p>
     *
     * @return 检测概览数据
     */
    @GetMapping("/detectionOverview")
    public Result<Map<String, Object>> getDetectionOverview() {
        Map<String, Object> overview = statisticsService.getDetectionOverview();
        return Result.success(overview);
    }

    /**
     * 获取教师概览统计数据
     */
    @GetMapping("/teacherOverview")
    public Result<Map<String, Object>> getTeacherOverview(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> overview = statisticsService.getTeacherOverview(userId);
        return Result.success(overview);
    }

    /**
     * 获取学生概览统计数据
     */
    @GetMapping("/studentOverview")
    public Result<Map<String, Object>> getStudentOverview(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> overview = statisticsService.getStudentOverview(userId);
        return Result.success(overview);
    }

    /**
     * 获取学生成绩趋势数据
     * <p>
     * 返回指定课程中某学生在各次作业中的成绩变化趋势。
     * </p>
     */
    @GetMapping("/gradeTrend")
    public Result<List<Map<String, Object>>> getGradeTrend(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long studentId) {
        List<Map<String, Object>> trend = statisticsService.getGradeTrend(courseId, studentId);
        return Result.success(trend);
    }
}
