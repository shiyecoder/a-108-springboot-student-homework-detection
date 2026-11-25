package com.homework.service;

import com.homework.common.PageResult;
import com.homework.dto.GradeDTO;
import com.homework.entity.Grade;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理服务接口
 * <p>
 * 定义成绩模块的所有业务操作，包括：
 * - 教师操作：批改评分、查看作业成绩列表、查看成绩统计、查看分数分布、导出成绩
 * - 学生操作：查看自己的成绩列表
 * </p>
 * <p>
 * 成绩统计信息包括：平均分、最高分、最低分、已批改人数等。
 * 分数分布按照分数段（0-59、60-69、70-79、80-89、90-100）进行统计。
 * </p>
 *
 * @author homework
 */
public interface GradeService {

    /**
     * 根据作业ID分页查询成绩列表
     * <p>
     * 教师查看某个作业的所有学生成绩，包含学生姓名和作业标题信息。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @return 分页成绩列表
     */
    PageResult<Grade> getGradesByAssignment(Long assignmentId, Integer pageNum, Integer pageSize);

    /**
     * 根据学生ID分页查询成绩列表
     * <p>
     * 学生查看自己所有作业的成绩，包含作业标题和教师评语。
     * </p>
     *
     * @param studentId 学生用户ID
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @return 分页成绩列表
     */
    PageResult<Grade> getGradesByStudent(Long studentId, Integer pageNum, Integer pageSize);

    /**
     * 教师批改评分
     * <p>
     * 处理流程：
     * 1. 检查该提交记录是否已有成绩
     * 2. 如果已有成绩，则更新评分和评语
     * 3. 如果没有成绩，则新增成绩记录
     * 4. 更新提交记录的状态为"已批改"（status=1）
     * </p>
     *
     * @param teacherId 评分教师ID
     * @param dto       评分信息（提交记录ID、分数、评语）
     */
    void gradeSubmission(Long teacherId, GradeDTO dto);

    /**
     * 获取作业成绩统计信息
     * <p>
     * 统计某个作业的成绩概况，包括：
     * - avgScore: 平均分
     * - maxScore: 最高分
     * - minScore: 最低分
     * - count: 已批改人数
     * </p>
     *
     * @param assignmentId 作业ID
     * @return 成绩统计信息的Map对象
     */
    Map<String, Object> getGradeStats(Long assignmentId);

    /**
     * 获取作业成绩分数段分布
     * <p>
     * 按照分数段统计各区间的人数，用于生成成绩分布图表。
     * 分数段划分：0-59（不及格）、60-69、70-79、80-89、90-100
     * </p>
     *
     * @param assignmentId 作业ID
     * @return 分数段分布列表，每项包含 range（分数段名称）和 count（人数）
     */
    List<Map<String, Object>> getScoreDistribution(Long assignmentId);

    /**
     * 导出作业成绩为Excel文件
     * <p>
     * 使用 Apache POI 生成 Excel 文件，包含以下列：
     * 学生姓名、学号、作业标题、分数、评语、批改时间。
     * 通过 HttpServletResponse 直接输出文件流供前端下载。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param response     HTTP响应对象（用于输出文件流）
     */
    void exportGrades(Long assignmentId, HttpServletResponse response);
}
