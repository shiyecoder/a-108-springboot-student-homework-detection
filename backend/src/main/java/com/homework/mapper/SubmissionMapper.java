package com.homework.mapper;

import com.homework.entity.Submission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 作业提交Mapper接口
 * 对应数据库表：submission
 */
@Mapper
public interface SubmissionMapper {

    /**
     * 根据ID查询提交记录
     */
    Submission findById(Long id);

    /**
     * 根据作业ID和学生ID查询提交记录
     */
    Submission findByAssignmentAndStudent(@Param("assignmentId") Long assignmentId,
                                          @Param("studentId") Long studentId);

    /**
     * 根据作业ID查询提交列表（关联sys_user获取学生信息）
     */
    List<Submission> findByAssignmentId(@Param("assignmentId") Long assignmentId);

    /**
     * 根据学生ID查询提交列表（关联assignment获取作业标题）
     */
    List<Submission> findByStudentId(@Param("studentId") Long studentId,
                                     @Param("assignmentId") Long assignmentId);

    /**
     * 新增提交记录
     */
    int insert(Submission s);

    /**
     * 更新提交记录
     */
    int update(Submission s);

    /**
     * 根据作业ID统计提交数量
     */
    int countByAssignmentId(Long assignmentId);

    /**
     * 统计提交总数
     */
    int countTotal();

    /**
     * 根据状态统计提交数量
     */
    int countByStatus(Integer status);

    /**
     * 按日期范围统计每日提交数量
     */
    List<Map<String, Object>> countByDateRange(@Param("startDate") String startDate,
                                                @Param("endDate") String endDate);
}
