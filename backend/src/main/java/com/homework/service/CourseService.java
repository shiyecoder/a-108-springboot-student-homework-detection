package com.homework.service;

import com.homework.common.PageResult;
import com.homework.dto.CourseDTO;
import com.homework.entity.Course;
import com.homework.entity.CourseStudent;

import java.util.List;

/**
 * 课程管理服务接口
 * <p>
 * 定义课程模块的所有业务操作，包括：
 * - 教师操作：创建课程、编辑课程、删除课程、查看自己的课程列表、查看选课学生、移除学生
 * - 学生操作：通过课程编号加入课程、查看已加入的课程列表
 * - 管理员操作：查看所有课程列表
 * </p>
 *
 * @author homework
 */
public interface CourseService {

    /**
     * 根据教师ID分页查询课程列表
     * <p>
     * 教师查看自己创建的所有课程，支持按课程名称模糊搜索。
     * </p>
     *
     * @param teacherId  教师用户ID
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param courseName 课程名称（模糊查询，可选）
     * @return 分页课程列表
     */
    PageResult<Course> getCourseListByTeacher(Long teacherId, Integer pageNum, Integer pageSize, String courseName);

    /**
     * 根据学生ID分页查询已加入的课程列表
     * <p>
     * 学生查看自己已加入的所有课程，支持按课程名称模糊搜索。
     * 通过 course_student 关联表进行查询。
     * </p>
     *
     * @param studentId  学生用户ID
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param courseName 课程名称（模糊查询，可选）
     * @return 分页课程列表
     */
    PageResult<Course> getCourseListByStudent(Long studentId, Integer pageNum, Integer pageSize, String courseName);

    /**
     * 分页查询所有课程列表（管理员视图）
     * <p>
     * 管理员查看系统中的所有课程，支持按课程名称和教师ID进行筛选。
     * </p>
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param courseName 课程名称（模糊查询，可选）
     * @param teacherId  教师ID（精确查询，可选）
     * @return 分页课程列表
     */
    PageResult<Course> getCourseList(Integer pageNum, Integer pageSize, String courseName, Long teacherId);

    /**
     * 根据ID查询课程详情
     *
     * @param id 课程ID
     * @return 课程实体对象
     */
    Course getCourseById(Long id);

    /**
     * 新增课程
     * <p>
     * 教师创建新课程，系统自动生成唯一的课程编号（格式：C + 6位随机数字），
     * 并设置当前教师为授课教师。
     * </p>
     *
     * @param teacherId 创建课程的教师ID
     * @param dto       课程信息（课程名称、描述、学期）
     */
    void addCourse(Long teacherId, CourseDTO dto);

    /**
     * 更新课程信息
     * <p>
     * 教师编辑已有课程的基本信息（课程名称、描述、学期）。
     * </p>
     *
     * @param dto 课程信息（必须包含课程ID）
     */
    void updateCourse(CourseDTO dto);

    /**
     * 删除课程
     * <p>
     * 根据课程ID删除课程记录。
     * 注意：删除课程前应确保没有关联的作业和选课记录。
     * </p>
     *
     * @param id 课程ID
     */
    void deleteCourse(Long id);

    /**
     * 学生通过课程编号加入课程
     * <p>
     * 处理流程：
     * 1. 根据课程编号查找课程，不存在则报错
     * 2. 检查学生是否已加入该课程，已加入则报错
     * 3. 插入选课记录到 course_student 表
     * </p>
     *
     * @param studentId  学生用户ID
     * @param courseCode 课程编号（教师创建课程时自动生成）
     */
    void joinCourse(Long studentId, String courseCode);

    /**
     * 查询课程的选课学生列表
     * <p>
     * 教师查看某门课程的所有选课学生信息，包括学生姓名和用户名。
     * </p>
     *
     * @param courseId 课程ID
     * @return 选课学生列表
     */
    List<CourseStudent> getCourseStudents(Long courseId);

    /**
     * 从课程中移除学生
     * <p>
     * 教师将某个学生从课程中移除，删除 course_student 关联记录。
     * </p>
     *
     * @param courseId  课程ID
     * @param studentId 学生用户ID
     */
    void removeStudent(Long courseId, Long studentId);
}
