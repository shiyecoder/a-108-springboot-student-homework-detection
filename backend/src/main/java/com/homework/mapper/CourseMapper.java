package com.homework.mapper;

import com.homework.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 课程Mapper接口
 * 对应数据库表：course
 */
@Mapper
public interface CourseMapper {

    /**
     * 根据ID查询课程
     */
    Course findById(Long id);

    /**
     * 根据课程编号查询课程
     */
    Course findByCourseCode(String courseCode);

    /**
     * 根据教师ID查询课程列表
     */
    List<Course> findByTeacherId(@Param("teacherId") Long teacherId,
                                 @Param("courseName") String courseName);

    /**
     * 根据学生ID查询课程列表（关联course_student表）
     */
    List<Course> findByStudentId(@Param("studentId") Long studentId,
                                 @Param("courseName") String courseName);

    /**
     * 条件查询课程列表（管理员视图）
     */
    List<Course> findList(@Param("courseName") String courseName,
                          @Param("teacherId") Long teacherId);

    /**
     * 新增课程
     */
    int insert(Course course);

    /**
     * 更新课程
     */
    int update(Course course);

    /**
     * 根据ID删除课程
     */
    int deleteById(Long id);

    /**
     * 统计课程总数
     */
    int countTotal();

    /**
     * 生成课程编号（基于最大ID）
     */
    String generateCourseCode();
}
