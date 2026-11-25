package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.dto.CourseDTO;
import com.homework.entity.Course;
import com.homework.entity.CourseStudent;
import com.homework.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 课程管理控制器
 * <p>
 * 处理课程管理相关的所有HTTP请求，包括：
 * - 管理员操作：查看所有课程列表
 * - 教师操作：创建/编辑/删除课程、查看自己的课程、管理选课学生
 * - 学生操作：通过课程编号加入课程、查看已加入的课程
 * </p>
 * <p>
 * 当前登录用户的ID通过登录拦截器设置在请求属性中（key: "userId"），
 * 控制器从 HttpServletRequest 中获取。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;

    /**
     * 分页查询所有课程列表（管理员视图）
     * <p>
     * 管理员查看系统中的所有课程，支持按课程名称和教师ID筛选。
     * </p>
     *
     * @param pageNum    当前页码（默认1）
     * @param pageSize   每页条数（默认10）
     * @param courseName 课程名称（模糊查询，可选）
     * @param teacherId  教师ID（精确查询，可选）
     * @return 分页课程列表
     */
    @GetMapping("/list")
    public Result<PageResult<Course>> getCourseList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String courseName,
            @RequestParam(required = false) Long teacherId) {
        PageResult<Course> pageResult = courseService.getCourseList(pageNum, pageSize, courseName, teacherId);
        return Result.success(pageResult);
    }

    /**
     * 教师查看自己的课程列表
     * <p>
     * 从请求属性中获取当前登录教师的ID，查询该教师创建的所有课程。
     * </p>
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param courseName 课程名称（模糊查询，可选）
     * @param request    HTTP请求对象
     * @return 分页课程列表
     */
    @GetMapping("/myList")
    public Result<PageResult<Course>> getMyList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String courseName,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Course> pageResult = courseService.getCourseListByTeacher(userId, pageNum, pageSize, courseName);
        return Result.success(pageResult);
    }

    /**
     * 学生查看已加入的课程列表
     * <p>
     * 从请求属性中获取当前登录学生的ID，查询该学生已加入的所有课程。
     * </p>
     *
     * @param pageNum    当前页码
     * @param pageSize   每页条数
     * @param courseName 课程名称（模糊查询，可选）
     * @param request    HTTP请求对象
     * @return 分页课程列表
     */
    @GetMapping("/studentList")
    public Result<PageResult<Course>> getStudentList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String courseName,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Course> pageResult = courseService.getCourseListByStudent(userId, pageNum, pageSize, courseName);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询课程详情
     *
     * @param id 课程ID
     * @return 课程详情
     */
    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable Long id) {
        Course course = courseService.getCourseById(id);
        return Result.success(course);
    }

    /**
     * 新增课程（教师操作）
     * <p>
     * 从请求属性中获取当前登录教师的ID作为课程创建者。
     * 系统会自动生成唯一的课程编号。
     * </p>
     *
     * @param dto     课程信息
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Void> addCourse(@RequestBody CourseDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        courseService.addCourse(userId, dto);
        return Result.success();
    }

    /**
     * 更新课程信息（教师操作）
     *
     * @param dto 课程信息（必须包含课程ID）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> updateCourse(@RequestBody CourseDTO dto) {
        courseService.updateCourse(dto);
        return Result.success();
    }

    /**
     * 删除课程
     *
     * @param id 课程ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success();
    }

    /**
     * 学生通过课程编号加入课程
     * <p>
     * 从请求属性中获取当前登录学生的ID，
     * 从请求体中获取课程编号（courseCode字段）。
     * </p>
     *
     * @param body    请求体（包含 courseCode 字段）
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping("/join")
    public Result<Void> joinCourse(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String courseCode = body.get("courseCode");
        if (courseCode == null || courseCode.trim().isEmpty()) {
            return Result.error("课程编号不能为空");
        }
        courseService.joinCourse(userId, courseCode.trim());
        return Result.success();
    }

    /**
     * 查询课程的选课学生列表
     *
     * @param courseId 课程ID
     * @return 选课学生列表
     */
    @GetMapping("/students/{courseId}")
    public Result<List<CourseStudent>> getCourseStudents(@PathVariable Long courseId) {
        List<CourseStudent> students = courseService.getCourseStudents(courseId);
        return Result.success(students);
    }

    /**
     * 从课程中移除学生（教师操作）
     *
     * @param courseId  课程ID
     * @param studentId 学生用户ID
     * @return 操作结果
     */
    @DeleteMapping("/removeStudent")
    public Result<Void> removeStudent(@RequestParam Long courseId, @RequestParam Long studentId) {
        courseService.removeStudent(courseId, studentId);
        return Result.success();
    }
}
