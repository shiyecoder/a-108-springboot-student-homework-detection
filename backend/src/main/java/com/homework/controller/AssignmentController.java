package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.dto.AssignmentDTO;
import com.homework.entity.Assignment;
import com.homework.service.AssignmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 作业管理控制器
 * <p>
 * 处理作业管理相关的所有HTTP请求，包括：
 * - 教师操作：发布作业、编辑作业、删除作业、查看自己发布的作业列表
 * - 学生操作：查看需要完成的作业列表
 * - 通用操作：按课程查看作业列表、查看作业详情
 * </p>
 * <p>
 * 作业列表查询结果中包含提交统计信息（已提交人数/应提交总人数），
 * 方便教师和学生了解作业提交进度。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/assignment")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    /**
     * 管理员查看所有作业列表
     */
    @GetMapping("/list")
    public Result<PageResult<Assignment>> getList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long courseId) {
        PageResult<Assignment> pageResult = assignmentService.getAssignmentList(pageNum, pageSize, title, courseId);
        return Result.success(pageResult);
    }

    /**
     * 教师查看自己发布的作业列表
     * <p>
     * 从请求属性中获取当前登录教师的ID，查询该教师在所有课程中发布的作业。
     * 每条作业包含课程名称和提交统计信息。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param title    作业标题（模糊查询，可选）
     * @param request  HTTP请求对象
     * @return 分页作业列表
     */
    @GetMapping("/teacherList")
    public Result<PageResult<Assignment>> getTeacherList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long courseId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Assignment> pageResult = assignmentService.getAssignmentsByTeacher(userId, pageNum, pageSize, title, courseId);
        return Result.success(pageResult);
    }

    /**
     * 学生查看需要完成的作业列表
     * <p>
     * 从请求属性中获取当前登录学生的ID，查询该学生所有已加入课程中的作业。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param title    作业标题（模糊查询，可选）
     * @param request  HTTP请求对象
     * @return 分页作业列表
     */
    @GetMapping("/studentList")
    public Result<PageResult<Assignment>> getStudentList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Long courseId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Assignment> pageResult = assignmentService.getAssignmentsByStudent(userId, pageNum, pageSize, title, courseId);
        return Result.success(pageResult);
    }

    /**
     * 按课程查看作业列表
     *
     * @param courseId 课程ID
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param title    作业标题（模糊查询，可选）
     * @return 分页作业列表
     */
    @GetMapping("/courseList/{courseId}")
    public Result<PageResult<Assignment>> getCourseList(
            @PathVariable Long courseId,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String title) {
        PageResult<Assignment> pageResult = assignmentService.getAssignmentsByCourse(courseId, pageNum, pageSize, title);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询作业详情
     *
     * @param id 作业ID
     * @return 作业详情
     */
    @GetMapping("/{id}")
    public Result<Assignment> getAssignmentById(@PathVariable Long id) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        return Result.success(assignment);
    }

    /**
     * 新增作业（教师操作）
     * <p>
     * 教师在指定课程下发布新作业。
     * 截止时间格式为 yyyy-MM-dd HH:mm:ss。
     * </p>
     *
     * @param dto 作业信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result<Void> addAssignment(@RequestBody AssignmentDTO dto) {
        assignmentService.addAssignment(dto);
        return Result.success();
    }

    /**
     * 更新作业信息（教师操作）
     *
     * @param dto 作业信息（必须包含作业ID）
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result<Void> updateAssignment(@RequestBody AssignmentDTO dto) {
        assignmentService.updateAssignment(dto);
        return Result.success();
    }

    /**
     * 删除作业（教师操作）
     *
     * @param id 作业ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return Result.success();
    }
}
