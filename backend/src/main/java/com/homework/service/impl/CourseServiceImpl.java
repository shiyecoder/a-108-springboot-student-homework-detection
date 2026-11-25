package com.homework.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.dto.CourseDTO;
import com.homework.entity.Course;
import com.homework.entity.CourseStudent;
import com.homework.mapper.CourseMapper;
import com.homework.mapper.CourseStudentMapper;
import com.homework.service.CourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * 课程管理服务实现类
 * <p>
 * 实现课程模块的所有业务逻辑，包括课程的增删改查、学生选课和退课等功能。
 * 课程编号采用 "C" + 6位随机数字的格式自动生成，确保唯一性。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;

    @Autowired
    private CourseStudentMapper courseStudentMapper;

    /**
     * 根据教师ID分页查询课程列表
     * <p>
     * 使用 PageHelper 进行物理分页，查询教师创建的所有课程。
     * </p>
     */
    @Override
    public PageResult<Course> getCourseListByTeacher(Long teacherId, Integer pageNum, Integer pageSize, String courseName) {
        // 设置分页参数，使用默认值兜底
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        // 执行查询（PageHelper 会自动拦截并添加分页SQL）
        List<Course> list = courseMapper.findByTeacherId(teacherId, courseName);
        PageInfo<Course> pageInfo = new PageInfo<>(list);

        // 封装分页结果
        PageResult<Course> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据学生ID分页查询已加入的课程列表
     * <p>
     * 通过 course_student 关联表查询学生已加入的课程。
     * </p>
     */
    @Override
    public PageResult<Course> getCourseListByStudent(Long studentId, Integer pageNum, Integer pageSize, String courseName) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Course> list = courseMapper.findByStudentId(studentId, courseName);
        PageInfo<Course> pageInfo = new PageInfo<>(list);

        PageResult<Course> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 分页查询所有课程列表（管理员视图）
     * <p>
     * 管理员可以查看系统中的所有课程，支持按课程名称和教师ID筛选。
     * </p>
     */
    @Override
    public PageResult<Course> getCourseList(Integer pageNum, Integer pageSize, String courseName, Long teacherId) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Course> list = courseMapper.findList(courseName, teacherId);
        PageInfo<Course> pageInfo = new PageInfo<>(list);

        PageResult<Course> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据ID查询课程详情
     */
    @Override
    public Course getCourseById(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        return course;
    }

    /**
     * 新增课程
     * <p>
     * 处理流程：
     * 1. 生成唯一的课程编号（格式：C + 6位随机数字）
     * 2. 设置教师ID和默认状态
     * 3. 插入课程记录
     * </p>
     */
    @Override
    public void addCourse(Long teacherId, CourseDTO dto) {
        Course course = new Course();
        course.setCourseName(dto.getCourseName());
        course.setDescription(dto.getDescription());
        course.setSemester(dto.getSemester());
        course.setTeacherId(teacherId);
        course.setStatus(Constants.STATUS_ENABLE);
        course.setCreateTime(new Date());
        course.setUpdateTime(new Date());

        // 生成唯一课程编号：C + 6位随机数字
        String courseCode = generateUniqueCourseCode();
        course.setCourseCode(courseCode);

        courseMapper.insert(course);
        log.info("新增课程成功: courseName={}, courseCode={}", dto.getCourseName(), courseCode);
    }

    /**
     * 更新课程信息
     */
    @Override
    public void updateCourse(CourseDTO dto) {
        Course course = courseMapper.findById(dto.getId());
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }

        // 更新课程基本信息
        if (dto.getCourseName() != null) {
            course.setCourseName(dto.getCourseName());
        }
        if (dto.getDescription() != null) {
            course.setDescription(dto.getDescription());
        }
        if (dto.getSemester() != null) {
            course.setSemester(dto.getSemester());
        }
        course.setUpdateTime(new Date());

        courseMapper.update(course);
        log.info("更新课程成功: id={}", dto.getId());
    }

    /**
     * 删除课程
     */
    @Override
    public void deleteCourse(Long id) {
        Course course = courseMapper.findById(id);
        if (course == null) {
            throw new RuntimeException("课程不存在");
        }
        courseMapper.deleteById(id);
        log.info("删除课程成功: id={}", id);
    }

    /**
     * 学生通过课程编号加入课程
     * <p>
     * 处理流程：
     * 1. 根据课程编号查找课程
     * 2. 检查学生是否已加入该课程
     * 3. 创建选课记录
     * </p>
     */
    @Override
    public void joinCourse(Long studentId, String courseCode) {
        // 根据课程编号查找课程
        Course course = courseMapper.findByCourseCode(courseCode);
        if (course == null) {
            throw new RuntimeException("课程编号不存在，请检查后重新输入");
        }

        // 检查学生是否已加入该课程
        CourseStudent existing = courseStudentMapper.findByCourseIdAndStudentId(course.getId(), studentId);
        if (existing != null) {
            throw new RuntimeException("您已加入该课程，请勿重复加入");
        }

        // 创建选课记录
        CourseStudent cs = new CourseStudent();
        cs.setCourseId(course.getId());
        cs.setStudentId(studentId);
        cs.setJoinTime(new Date());

        courseStudentMapper.insert(cs);
        log.info("学生加入课程成功: studentId={}, courseId={}, courseCode={}", studentId, course.getId(), courseCode);
    }

    /**
     * 查询课程的选课学生列表
     */
    @Override
    public List<CourseStudent> getCourseStudents(Long courseId) {
        return courseStudentMapper.findByCourseId(courseId);
    }

    /**
     * 从课程中移除学生
     */
    @Override
    public void removeStudent(Long courseId, Long studentId) {
        CourseStudent existing = courseStudentMapper.findByCourseIdAndStudentId(courseId, studentId);
        if (existing == null) {
            throw new RuntimeException("该学生未加入此课程");
        }
        courseStudentMapper.deleteByCourseIdAndStudentId(courseId, studentId);
        log.info("移除学生成功: courseId={}, studentId={}", courseId, studentId);
    }

    /**
     * 生成唯一的课程编号
     * <p>
     * 格式：C + 6位随机数字（如 C382947）。
     * 通过循环检查确保生成的编号在数据库中不存在。
     * </p>
     *
     * @return 唯一的课程编号字符串
     */
    private String generateUniqueCourseCode() {
        Random random = new Random();
        String code;
        do {
            // 生成6位随机数字
            int num = 100000 + random.nextInt(900000);
            code = "C" + num;
        } while (courseMapper.findByCourseCode(code) != null);
        return code;
    }
}
