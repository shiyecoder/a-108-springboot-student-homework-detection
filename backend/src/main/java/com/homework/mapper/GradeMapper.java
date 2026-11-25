package com.homework.mapper;

import com.homework.entity.Grade;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 成绩/评分Mapper接口
 * 对应数据库表：grade
 */
@Mapper
public interface GradeMapper {

    /**
     * 根据ID查询成绩
     */
    Grade findById(Long id);

    /**
     * 根据提交记录ID查询成绩
     */
    Grade findBySubmissionId(Long submissionId);

    /**
     * 根据作业ID查询成绩列表（关联submission、sys_user获取学生信息）
     */
    List<Grade> findByAssignmentId(@Param("assignmentId") Long assignmentId);

    /**
     * 根据学生ID查询成绩列表（关联submission、assignment获取作业标题）
     */
    List<Grade> findByStudentId(@Param("studentId") Long studentId);

    /**
     * 新增成绩
     */
    int insert(Grade g);

    /**
     * 更新成绩
     */
    int update(Grade g);

    /**
     * 获取作业成绩统计（平均分、最高分、最低分、人数）
     */
    Map<String, Object> getStatsByAssignmentId(Long assignmentId);

    /**
     * 获取作业成绩分数段分布
     */
    List<Map<String, Object>> getScoreDistribution(Long assignmentId);

    /**
     * 获取学生成绩趋势（按作业创建时间排序）
     */
    List<Map<String, Object>> getGradeTrend(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    /**
     * 获取学生的平均成绩
     */
    Double getAvgScoreByStudentId(@Param("studentId") Long studentId);
}
