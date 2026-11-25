package com.homework.mapper;

import com.homework.entity.Assignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 作业Mapper接口
 * 对应数据库表：assignment
 */
@Mapper
public interface AssignmentMapper {

    /**
     * 根据ID查询作业
     */
    Assignment findById(Long id);

    /**
     * 根据课程ID查询作业列表
     */
    List<Assignment> findByCourseId(@Param("courseId") Long courseId,
                                    @Param("title") String title);

    /**
     * 根据教师ID查询作业列表（关联course表）
     */
    List<Assignment> findByTeacherId(@Param("teacherId") Long teacherId,
                                     @Param("title") String title,
                                     @Param("courseId") Long courseId);

    /**
     * 根据学生ID查询作业列表（关联course、course_student表）
     */
    List<Assignment> findByStudentId(@Param("studentId") Long studentId,
                                     @Param("title") String title,
                                     @Param("courseId") Long courseId);

    /**
     * 条件查询作业列表（管理员视图，含课程名称）
     */
    List<Assignment> findList(@Param("title") String title,
                              @Param("courseId") Long courseId);

    /**
     * 新增作业
     */
    int insert(Assignment a);

    /**
     * 更新作业
     */
    int update(Assignment a);

    /**
     * 根据ID删除作业
     */
    int deleteById(Long id);

    /**
     * 统计作业总数
     */
    int countTotal();

    /**
     * 统计最近N天内创建的作业数量
     */
    int countRecentDays(@Param("days") int days);
}
