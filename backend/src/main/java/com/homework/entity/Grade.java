package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 成绩/评分实体类
 * 对应数据库表：grade
 */
@Data
public class Grade {

    /** 成绩主键ID */
    private Long id;

    /** 提交记录ID（关联submission表） */
    private Long submissionId;

    /** 评分分数 */
    private BigDecimal score;

    /** 教师评语 */
    private String comment;

    /** 评分教师ID（关联sys_user表） */
    private Long teacherId;

    /** 评分时间 */
    private Date gradeTime;

    /** 学生姓名（非数据库字段） */
    private String studentName;

    /** 作业标题（非数据库字段） */
    private String assignmentTitle;

    /** 学生用户名（非数据库字段） */
    private String username;
}
