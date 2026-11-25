package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.dto.GradeDTO;
import com.homework.entity.Grade;
import com.homework.service.GradeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理控制器
 * <p>
 * 处理成绩管理相关的所有HTTP请求，包括：
 * - 教师操作：批改评分、查看作业成绩列表、查看成绩统计和分布、导出成绩Excel
 * - 学生操作：查看自己的成绩列表
 * </p>
 * <p>
 * 成绩统计功能提供平均分、最高分、最低分等数据，
 * 分数分布功能按分数段统计人数，用于前端图表展示。
 * 成绩导出功能生成 .xlsx 格式的 Excel 文件供教师下载。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/grade")
public class GradeController {

    @Autowired
    private GradeService gradeService;

    /**
     * 根据作业ID查看成绩列表（教师视图）
     * <p>
     * 教师查看某个作业的所有学生成绩，包含学生姓名、分数和评语。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @return 分页成绩列表
     */
    @GetMapping("/list/{assignmentId}")
    public Result<PageResult<Grade>> getGradesByAssignment(
            @PathVariable Long assignmentId,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        PageResult<Grade> pageResult = gradeService.getGradesByAssignment(assignmentId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 学生查看自己的成绩列表
     * <p>
     * 从请求属性中获取当前登录学生的ID，查询该学生所有作业的成绩。
     * 每条成绩记录包含作业标题、分数和教师评语。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param request  HTTP请求对象
     * @return 分页成绩列表
     */
    @GetMapping("/myList")
    public Result<PageResult<Grade>> getMyGrades(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Grade> pageResult = gradeService.getGradesByStudent(userId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 教师批改评分
     * <p>
     * 从请求属性中获取当前登录教师的ID作为评分教师。
     * 如果该提交记录已有成绩则更新，没有则新增。
     * 评分后会自动更新提交记录的状态为"已批改"。
     * </p>
     *
     * @param dto     评分信息（提交记录ID、分数、评语）
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping("/grade")
    public Result<Void> gradeSubmission(@RequestBody GradeDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        gradeService.gradeSubmission(userId, dto);
        return Result.success();
    }

    /**
     * 获取作业成绩统计信息
     * <p>
     * 返回指定作业的成绩统计数据，包括平均分、最高分、最低分和已批改人数。
     * </p>
     *
     * @param assignmentId 作业ID
     * @return 成绩统计信息
     */
    @GetMapping("/stats/{assignmentId}")
    public Result<Map<String, Object>> getGradeStats(@PathVariable Long assignmentId) {
        Map<String, Object> stats = gradeService.getGradeStats(assignmentId);
        return Result.success(stats);
    }

    /**
     * 获取作业成绩分数段分布
     * <p>
     * 返回指定作业的分数段分布数据，用于前端生成成绩分布图表。
     * 分数段：0-59（不及格）、60-69、70-79、80-89、90-100。
     * </p>
     *
     * @param assignmentId 作业ID
     * @return 分数段分布列表
     */
    @GetMapping("/distribution/{assignmentId}")
    public Result<List<Map<String, Object>>> getScoreDistribution(@PathVariable Long assignmentId) {
        List<Map<String, Object>> distribution = gradeService.getScoreDistribution(assignmentId);
        return Result.success(distribution);
    }

    /**
     * 导出作业成绩为Excel文件
     * <p>
     * 生成 .xlsx 格式的 Excel 文件，包含学生姓名、学号、作业标题、分数、评语、批改时间。
     * 文件通过 HttpServletResponse 直接输出，浏览器会自动触发文件下载。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param response     HTTP响应对象
     */
    @GetMapping("/export/{assignmentId}")
    public void exportGrades(@PathVariable Long assignmentId, HttpServletResponse response) {
        gradeService.exportGrades(assignmentId, response);
    }
}
