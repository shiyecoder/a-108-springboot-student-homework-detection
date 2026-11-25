package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 课程实体类
 * 对应数据库表：course
 */
@Data
public class Course {

    /** 课程主键ID */
    private Long id;

    /** 课程名称 */
    private String courseName;

    /** 课程描述 */
    private String description;

    /** 学期（如：2025-2026-1） */
    private String semester;

    /** 课程编号 */
    private String courseCode;

    /** 授课教师ID（关联sys_user表） */
    private Long teacherId;

    /** 课程状态（0-已结束，1-进行中） */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 授课教师姓名（非数据库字段） */
    private String teacherName;

    /** 学生人数（非数据库字段） */
    private Integer studentCount;

    /** 学生加入时间（非数据库字段） */
    private Date joinTime;
}
