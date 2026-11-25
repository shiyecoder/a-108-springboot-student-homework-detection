package com.homework.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.dto.AssignmentDTO;
import com.homework.entity.Assignment;
import com.homework.mapper.AssignmentMapper;
import com.homework.mapper.CourseStudentMapper;
import com.homework.mapper.SubmissionMapper;
import com.homework.service.AssignmentService;
import com.homework.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 作业管理服务实现类
 * <p>
 * 实现作业模块的所有业务逻辑，包括作业的增删改查。
 * 查询作业列表时会自动计算每个作业的提交统计信息：
 * - submitCount：已提交人数（从 submission 表统计）
 * - totalCount：应提交总人数（从 course_student 表统计该课程的选课人数）
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class AssignmentServiceImpl implements AssignmentService {

    @Autowired
    private AssignmentMapper assignmentMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    @Autowired
    private CourseStudentMapper courseStudentMapper;

    /**
     * 管理员分页查询所有作业列表
     */
    @Override
    public PageResult<Assignment> getAssignmentList(Integer pageNum, Integer pageSize, String title, Long courseId) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Assignment> list = assignmentMapper.findList(title, courseId);
        PageInfo<Assignment> pageInfo = new PageInfo<>(list);

        fillSubmitStats(pageInfo.getList());

        PageResult<Assignment> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据教师ID分页查询作业列表
     * <p>
     * 查询教师在所有课程中发布的作业，并为每条作业补充提交统计信息。
     * </p>
     */
    @Override
    public PageResult<Assignment> getAssignmentsByTeacher(Long teacherId, Integer pageNum, Integer pageSize, String title, Long courseId) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Assignment> list = assignmentMapper.findByTeacherId(teacherId, title, courseId);
        PageInfo<Assignment> pageInfo = new PageInfo<>(list);

        // 为每条作业补充提交统计信息
        fillSubmitStats(pageInfo.getList());

        PageResult<Assignment> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据学生ID分页查询作业列表
     * <p>
     * 查询学生所有已加入课程中的作业列表。
     * </p>
     */
    @Override
    public PageResult<Assignment> getAssignmentsByStudent(Long studentId, Integer pageNum, Integer pageSize, String title, Long courseId) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Assignment> list = assignmentMapper.findByStudentId(studentId, title, courseId);
        PageInfo<Assignment> pageInfo = new PageInfo<>(list);

        // 为每条作业补充提交统计信息
        fillSubmitStats(pageInfo.getList());

        PageResult<Assignment> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据课程ID分页查询作业列表
     */
    @Override
    public PageResult<Assignment> getAssignmentsByCourse(Long courseId, Integer pageNum, Integer pageSize, String title) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Assignment> list = assignmentMapper.findByCourseId(courseId, title);
        PageInfo<Assignment> pageInfo = new PageInfo<>(list);

        // 为每条作业补充提交统计信息
        fillSubmitStats(pageInfo.getList());

        PageResult<Assignment> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据ID查询作业详情
     */
    @Override
    public Assignment getAssignmentById(Long id) {
        Assignment assignment = assignmentMapper.findById(id);
        if (assignment == null) {
            throw new RuntimeException("作业不存在");
        }
        return assignment;
    }

    /**
     * 新增作业
     * <p>
     * 将截止时间字符串解析为 Date 对象后插入数据库。
     * </p>
     */
    @Override
    public void addAssignment(AssignmentDTO dto) {
        Assignment assignment = new Assignment();
        assignment.setTitle(dto.getTitle());
        assignment.setDescription(dto.getDescription());
        assignment.setCourseId(dto.getCourseId());
        assignment.setFileType(dto.getFileType());
        assignment.setCreateTime(new Date());
        assignment.setUpdateTime(new Date());

        // 解析截止时间字符串为 Date 对象
        if (dto.getDeadline() != null && !dto.getDeadline().isEmpty()) {
            Date deadline = DateUtil.parseDateTime(dto.getDeadline());
            if (deadline == null) {
                throw new RuntimeException("截止时间格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
            assignment.setDeadline(deadline);
        }

        assignmentMapper.insert(assignment);
        log.info("新增作业成功: title={}, courseId={}", dto.getTitle(), dto.getCourseId());
    }

    /**
     * 更新作业信息
     */
    @Override
    public void updateAssignment(AssignmentDTO dto) {
        Assignment assignment = assignmentMapper.findById(dto.getId());
        if (assignment == null) {
            throw new RuntimeException("作业不存在");
        }

        if (dto.getTitle() != null) {
            assignment.setTitle(dto.getTitle());
        }
        if (dto.getDescription() != null) {
            assignment.setDescription(dto.getDescription());
        }
        if (dto.getCourseId() != null) {
            assignment.setCourseId(dto.getCourseId());
        }
        if (dto.getFileType() != null) {
            assignment.setFileType(dto.getFileType());
        }
        if (dto.getDeadline() != null && !dto.getDeadline().isEmpty()) {
            Date deadline = DateUtil.parseDateTime(dto.getDeadline());
            if (deadline == null) {
                throw new RuntimeException("截止时间格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
            }
            assignment.setDeadline(deadline);
        }
        assignment.setUpdateTime(new Date());

        assignmentMapper.update(assignment);
        log.info("更新作业成功: id={}", dto.getId());
    }

    /**
     * 删除作业
     */
    @Override
    public void deleteAssignment(Long id) {
        Assignment assignment = assignmentMapper.findById(id);
        if (assignment == null) {
            throw new RuntimeException("作业不存在");
        }
        assignmentMapper.deleteById(id);
        log.info("删除作业成功: id={}", id);
    }

    /**
     * 为作业列表中的每条作业补充提交统计信息
     * <p>
     * 遍历作业列表，根据作业ID统计已提交人数，
     * 根据课程ID统计应提交总人数（即选课人数）。
     * </p>
     *
     * @param list 作业列表
     */
    private void fillSubmitStats(List<Assignment> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Assignment assignment : list) {
            // 统计已提交人数
            int submitCount = submissionMapper.countByAssignmentId(assignment.getId());
            assignment.setSubmitCount(submitCount);

            // 统计应提交总人数（课程选课人数）
            if (assignment.getCourseId() != null) {
                int totalCount = courseStudentMapper.countByCourseId(assignment.getCourseId());
                assignment.setTotalCount(totalCount);
            } else {
                assignment.setTotalCount(0);
            }
        }
    }
}
