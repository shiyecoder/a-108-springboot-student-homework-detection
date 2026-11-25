package com.homework.service;

import com.homework.common.PageResult;
import com.homework.dto.AssignmentDTO;
import com.homework.entity.Assignment;

/**
 * 作业管理服务接口
 * <p>
 * 定义作业模块的所有业务操作，包括：
 * - 教师操作：发布作业、编辑作业、删除作业、查看自己发布的作业列表
 * - 学生操作：查看需要完成的作业列表
 * - 通用操作：按课程查看作业列表、查看作业详情
 * </p>
 * <p>
 * 作业列表查询会附带统计信息：已提交人数（submitCount）和应提交总人数（totalCount），
 * 方便教师了解作业提交进度。
 * </p>
 *
 * @author homework
 */
public interface AssignmentService {

    /**
     * 管理员分页查询所有作业列表
     */
    PageResult<Assignment> getAssignmentList(Integer pageNum, Integer pageSize, String title, Long courseId);

    /**
     * 根据教师ID分页查询作业列表
     * <p>
     * 教师查看自己在所有课程中发布的作业，支持按作业标题模糊搜索。
     * 每条作业记录包含课程名称、已提交人数和应提交总人数。
     * </p>
     *
     * @param teacherId 教师用户ID
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param title     作业标题（模糊查询，可选）
     * @return 分页作业列表
     */
    PageResult<Assignment> getAssignmentsByTeacher(Long teacherId, Integer pageNum, Integer pageSize, String title, Long courseId);

    /**
     * 根据学生ID分页查询作业列表
     * <p>
     * 学生查看自己所有已加入课程中的作业，支持按作业标题模糊搜索。
     * 通过 course_student 关联表确定学生所属课程。
     * </p>
     *
     * @param studentId 学生用户ID
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param title     作业标题（模糊查询，可选）
     * @return 分页作业列表
     */
    PageResult<Assignment> getAssignmentsByStudent(Long studentId, Integer pageNum, Integer pageSize, String title, Long courseId);

    /**
     * 根据课程ID分页查询作业列表
     * <p>
     * 查看某门课程下的所有作业，支持按作业标题模糊搜索。
     * </p>
     *
     * @param courseId  课程ID
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @param title    作业标题（模糊查询，可选）
     * @return 分页作业列表
     */
    PageResult<Assignment> getAssignmentsByCourse(Long courseId, Integer pageNum, Integer pageSize, String title);

    /**
     * 根据ID查询作业详情
     *
     * @param id 作业ID
     * @return 作业实体对象
     */
    Assignment getAssignmentById(Long id);

    /**
     * 新增作业
     * <p>
     * 教师在指定课程下发布新作业，需要将截止时间字符串解析为 Date 对象。
     * </p>
     *
     * @param dto 作业信息（标题、描述、课程ID、文件类型、截止时间）
     */
    void addAssignment(AssignmentDTO dto);

    /**
     * 更新作业信息
     * <p>
     * 教师编辑已发布的作业信息，包括标题、描述、文件类型和截止时间。
     * </p>
     *
     * @param dto 作业信息（必须包含作业ID）
     */
    void updateAssignment(AssignmentDTO dto);

    /**
     * 删除作业
     * <p>
     * 根据作业ID删除作业记录。
     * </p>
     *
     * @param id 作业ID
     */
    void deleteAssignment(Long id);
}
