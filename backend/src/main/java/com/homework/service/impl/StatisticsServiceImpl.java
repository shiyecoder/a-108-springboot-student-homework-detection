package com.homework.service.impl;

import com.homework.entity.Assignment;
import com.homework.entity.Course;
import com.homework.entity.DetectionTask;
import com.homework.mapper.*;
import com.homework.service.StatisticsService;
import com.homework.vo.StatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 系统统计服务实现类
 * <p>
 * 实现系统首页仪表盘和数据分析所需的所有统计逻辑。
 * 通过调用各 Mapper 层的统计方法获取原始数据，
 * 然后进行汇总和格式化处理，返回前端图表所需的数据格式。
 * </p>
 * <p>
 * 依赖的 Mapper：
 * - SysUserMapper：用户统计
 * - CourseMapper：课程统计
 * - CourseStudentMapper：课程选课人数统计
 * - AssignmentMapper：作业统计
 * - SubmissionMapper：提交统计
 * - DetectionTaskMapper：检测任务统计
 * - DetectionResultMapper：检测结果统计
 * - GradeMapper：成绩统计
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CourseStudentMapper courseStudentMapper;

    @Autowired
    private AssignmentMapper assignmentMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    @Autowired
    private DetectionTaskMapper detectionTaskMapper;

    @Autowired
    private DetectionResultMapper detectionResultMapper;

    @Autowired
    private GradeMapper gradeMapper;

    /**
     * 获取系统概览统计数据
     * <p>
     * 分别调用各 Mapper 的统计方法获取各类数据的总量：
     * - 用户总数、教师数量（roleId=2）、学生数量（roleId=3）
     * - 课程总数、作业总数、提交总数、检测任务总数
     * </p>
     * <p>
     * 角色ID约定：1-管理员，2-教师，3-学生
     * </p>
     *
     * @return 系统概览统计数据
     */
    @Override
    public StatisticsVO getOverviewStats() {
        StatisticsVO vo = new StatisticsVO();

        // 统计用户数量
        vo.setUserCount(sysUserMapper.countTotal());
        vo.setTeacherCount(sysUserMapper.countByRoleId(2L));
        vo.setStudentCount(sysUserMapper.countByRoleId(3L));

        // 统计课程、作业、提交、检测任务数量
        vo.setCourseCount(courseMapper.countTotal());
        vo.setAssignmentCount(assignmentMapper.countTotal());
        vo.setSubmissionCount(submissionMapper.countTotal());
        vo.setDetectionCount(detectionTaskMapper.countTotal());

        log.debug("系统概览统计: users={}, teachers={}, students={}, courses={}, assignments={}, submissions={}, detections={}",
                vo.getUserCount(), vo.getTeacherCount(), vo.getStudentCount(),
                vo.getCourseCount(), vo.getAssignmentCount(), vo.getSubmissionCount(), vo.getDetectionCount());

        return vo;
    }

    /**
     * 获取用户角色分布数据
     * <p>
     * 分别统计管理员（roleId=1）、教师（roleId=2）、学生（roleId=3）的数量，
     * 封装为前端图表所需的 [{name, value}] 格式。
     * </p>
     *
     * @return 角色分布列表
     */
    @Override
    public List<Map<String, Object>> getUserRoleDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 统计管理员数量
        Map<String, Object> adminMap = new HashMap<>();
        adminMap.put("name", "管理员");
        adminMap.put("value", sysUserMapper.countByRoleId(1L));
        result.add(adminMap);

        // 统计教师数量
        Map<String, Object> teacherMap = new HashMap<>();
        teacherMap.put("name", "教师");
        teacherMap.put("value", sysUserMapper.countByRoleId(2L));
        result.add(teacherMap);

        // 统计学生数量
        Map<String, Object> studentMap = new HashMap<>();
        studentMap.put("name", "学生");
        studentMap.put("value", sysUserMapper.countByRoleId(3L));
        result.add(studentMap);

        return result;
    }

    /**
     * 获取课程学生数量统计
     * <p>
     * 查询所有课程列表，对每个课程统计选课学生人数。
     * 通过 CourseStudentMapper.countByCourseId 获取每个课程的选课人数。
     * </p>
     *
     * @return 课程学生数量列表
     */
    @Override
    public List<Map<String, Object>> getCourseStudentCount() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 查询所有课程
        List<Course> courses = courseMapper.findList(null, null);
        if (courses != null) {
            for (Course course : courses) {
                Map<String, Object> map = new HashMap<>();
                map.put("name", course.getCourseName());
                map.put("value", courseStudentMapper.countByCourseId(course.getId()));
                result.add(map);
            }
        }

        return result;
    }

    /**
     * 获取提交趋势数据
     * <p>
     * 计算日期范围（当前日期往前推N天），调用 SubmissionMapper 的按日期范围统计方法，
     * 获取每天的提交数量。如果某天没有提交记录，该天不会出现在结果中。
     * </p>
     *
     * @param days 统计天数
     * @return 每日提交数量列表
     */
    @Override
    public List<Map<String, Object>> getSubmissionTrend(int days) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        // 计算起始日期
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -(days - 1));
        String startDate = sdf.format(calendar.getTime());
        String endDate = sdf.format(new Date());

        // 查询日期范围内的每日提交数量
        List<Map<String, Object>> dbResult = submissionMapper.countByDateRange(startDate, endDate);

        // 构建完整的日期序列（补充没有提交记录的日期）
        Map<String, Object> dateCountMap = new HashMap<>();
        if (dbResult != null) {
            for (Map<String, Object> item : dbResult) {
                String date = String.valueOf(item.get("date"));
                dateCountMap.put(date, item.get("count"));
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -(days - 1));

        for (int i = 0; i < days; i++) {
            String dateStr = sdf.format(cal.getTime());
            Map<String, Object> map = new HashMap<>();
            map.put("date", dateStr);
            map.put("count", dateCountMap.getOrDefault(dateStr, 0));
            result.add(map);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        return result;
    }

    /**
     * 获取成绩分数段分布
     * <p>
     * 调用 GradeMapper 的分数段分布统计方法。
     * 如果指定了作业ID，则只统计该作业的成绩分布；
     * 如果未指定（assignmentId 为 null），则统计所有作业的成绩分布。
     * </p>
     * <p>
     * 分数段划分：0-59（不及格）、60-69、70-79、80-89、90-100
     * </p>
     *
     * @param assignmentId 作业ID（可选）
     * @return 分数段分布列表
     */
    @Override
    public List<Map<String, Object>> getGradeDistribution(Long assignmentId) {
        return gradeMapper.getScoreDistribution(assignmentId);
    }

    /**
     * 获取检测任务状态分布
     * <p>
     * 分别统计各状态的检测任务数量：
     * - 待执行（status=0）
     * - 执行中（status=1）
     * - 已完成（status=2）
     * - 失败（status=3）
     * </p>
     *
     * @return 检测状态分布列表
     */
    @Override
    public List<Map<String, Object>> getDetectionStatusDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();

        String[] statusNames = {"待执行", "执行中", "已完成", "失败"};
        for (int i = 0; i < statusNames.length; i++) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", statusNames[i]);
            map.put("value", detectionTaskMapper.countByStatus(i));
            result.add(map);
        }

        return result;
    }

    /**
     * 获取最近发布的作业列表
     * <p>
     * 查询所有作业列表，按创建时间降序排序后取前N条。
     * 每条记录包含作业ID、标题、课程名称、截止时间和创建时间。
     * </p>
     *
     * @param limit 返回的作业数量上限
     * @return 最近作业列表
     */
    @Override
    public List<Map<String, Object>> getRecentAssignments(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 查询所有作业（含课程名称）
        List<Assignment> assignments = assignmentMapper.findList(null, null);
        if (assignments != null) {
            // 按创建时间降序排序
            assignments.sort((a, b) -> {
                if (a.getCreateTime() == null && b.getCreateTime() == null) return 0;
                if (a.getCreateTime() == null) return 1;
                if (b.getCreateTime() == null) return -1;
                return b.getCreateTime().compareTo(a.getCreateTime());
            });

            // 取前 limit 条
            int count = Math.min(limit, assignments.size());
            for (int i = 0; i < count; i++) {
                Assignment assignment = assignments.get(i);
                Map<String, Object> map = new HashMap<>();
                map.put("id", assignment.getId());
                map.put("title", assignment.getTitle());
                map.put("courseName", assignment.getCourseName() != null ? assignment.getCourseName() : "未知课程");
                map.put("deadline", assignment.getDeadline() != null ? sdf.format(assignment.getDeadline()) : "无截止时间");
                map.put("createTime", assignment.getCreateTime() != null ? sdf.format(assignment.getCreateTime()) : "");
                result.add(map);
            }
        }

        return result;
    }

    /**
     * 获取检测概览数据
     * <p>
     * 统计检测任务的总体情况：
     * - totalTasks：检测任务总数
     * - completedTasks：已完成的检测任务数
     * - avgSimilarity：所有已完成任务的检测结果平均相似度
     * </p>
     * <p>
     * 平均相似度的计算方式：遍历所有已完成任务，获取每个任务的平均相似度，
     * 再计算所有任务平均相似度的总平均值。
     * </p>
     *
     * @return 检测概览数据
     */
    @Override
    public Map<String, Object> getDetectionOverview() {
        Map<String, Object> result = new HashMap<>();

        // 检测任务总数
        int totalTasks = detectionTaskMapper.countTotal();
        result.put("totalTasks", totalTasks);

        // 已完成的检测任务数
        int completedTasks = detectionTaskMapper.countByStatus(2);
        result.put("completedTasks", completedTasks);

        // 计算所有检测结果的平均相似度
        double avgSimilarity = 0.0;
        if (completedTasks > 0) {
            // 获取所有已完成任务的检测结果，计算总平均相似度
            List<DetectionTask> completedTaskList = detectionTaskMapper.findList(null, 2);
            double totalSimilarity = 0.0;
            int taskWithResultCount = 0;

            for (DetectionTask task : completedTaskList) {
                Double taskAvg = detectionResultMapper.getAvgSimilarityByTaskId(task.getId());
                if (taskAvg != null) {
                    totalSimilarity += taskAvg;
                    taskWithResultCount++;
                }
            }

            if (taskWithResultCount > 0) {
                avgSimilarity = Math.round(totalSimilarity / taskWithResultCount * 100.0) / 100.0;
            }
        }
        result.put("avgSimilarity", avgSimilarity);

        return result;
    }

    @Override
    public List<Map<String, Object>> getGradeTrend(Long courseId, Long studentId) {
        return gradeMapper.getGradeTrend(courseId, studentId);
    }

    @Override
    public Map<String, Object> getTeacherOverview(Long teacherId) {
        Map<String, Object> result = new HashMap<>();
        List<Course> courses = courseMapper.findByTeacherId(teacherId, null);
        int courseCount = courses != null ? courses.size() : 0;
        result.put("courseCount", courseCount);

        List<Assignment> assignments = assignmentMapper.findByTeacherId(teacherId, null, null);
        int assignmentCount = assignments != null ? assignments.size() : 0;
        result.put("assignmentCount", assignmentCount);

        int totalSubmissions = 0;
        int pendingGrade = 0;
        if (assignments != null) {
            for (Assignment a : assignments) {
                int subCount = submissionMapper.countByAssignmentId(a.getId());
                totalSubmissions += subCount;
            }
            pendingGrade = submissionMapper.countByStatus(1);
        }
        result.put("submissionCount", totalSubmissions);
        result.put("pendingGradeCount", pendingGrade);

        int studentCount = 0;
        if (courses != null) {
            for (Course c : courses) {
                studentCount += courseStudentMapper.countByCourseId(c.getId());
            }
        }
        result.put("studentCount", studentCount);

        return result;
    }

    @Override
    public Map<String, Object> getStudentOverview(Long studentId) {
        Map<String, Object> result = new HashMap<>();
        int courseCount = courseStudentMapper.countByStudentId(studentId);
        result.put("courseCount", courseCount);

        List<Assignment> assignments = assignmentMapper.findByStudentId(studentId, null, null);
        int totalAssignments = assignments != null ? assignments.size() : 0;
        result.put("assignmentCount", totalAssignments);

        int submittedCount = 0;
        int pendingCount = 0;
        if (assignments != null) {
            for (Assignment a : assignments) {
                com.homework.entity.Submission sub = submissionMapper.findByAssignmentAndStudent(a.getId(), studentId);
                if (sub != null) {
                    submittedCount++;
                } else {
                    pendingCount++;
                }
            }
        }
        result.put("submittedCount", submittedCount);
        result.put("pendingCount", pendingCount);

        Double avgScore = gradeMapper.getAvgScoreByStudentId(studentId);
        result.put("avgScore", avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : 0);

        return result;
    }
}
