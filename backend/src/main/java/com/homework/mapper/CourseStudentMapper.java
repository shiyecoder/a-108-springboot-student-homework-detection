package com.homework.mapper;

import com.homework.entity.CourseStudent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程-学生关联Mapper接口
 * 对应数据库表：course_student
 */
@Mapper
public interface CourseStudentMapper {

    /**
     * 根据课程ID查询选课学生列表（关联sys_user获取学生信息）
     */
    List<CourseStudent> findByCourseId(Long courseId);

    /**
     * 根据课程ID和学生ID查询选课记录
     */
    CourseStudent findByCourseIdAndStudentId(@Param("courseId") Long courseId,
                                             @Param("studentId") Long studentId);

    /**
     * 新增选课记录
     */
    int insert(CourseStudent cs);

    /**
     * 根据课程ID和学生ID删除选课记录
     */
    int deleteByCourseIdAndStudentId(@Param("courseId") Long courseId,
                                     @Param("studentId") Long studentId);

    /**
     * 根据课程ID统计选课人数
     */
    int countByCourseId(Long courseId);

    /**
     * 根据学生ID统计选课数量
     */
    int countByStudentId(Long studentId);
}
