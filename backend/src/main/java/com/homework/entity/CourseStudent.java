package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课程-学生关联实体类
 * 对应数据库表：course_student
 */
@Data
public class CourseStudent {

    /** 主键ID */
    private Long id;

    /** 课程ID（关联course表） */
    private Long courseId;

    /** 学生ID（关联sys_user表） */
    private Long studentId;

    /** 加入时间 */
    private Date joinTime;

    /** 学生姓名（非数据库字段） */
    private String studentName;

    /** 学生用户名（非数据库字段） */
    private String username;
}
