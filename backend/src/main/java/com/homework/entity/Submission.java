package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 作业提交实体类
 * 对应数据库表：submission
 */
@Data
public class Submission {

    /** 提交记录主键ID */
    private Long id;

    /** 作业ID（关联assignment表） */
    private Long assignmentId;

    /** 提交学生ID（关联sys_user表） */
    private Long studentId;

    /** 提交文件存储路径 */
    private String filePath;

    /** 提交文件名称 */
    private String fileName;

    /** 提交文件类型 */
    private String fileType;

    /** 提交时间 */
    private Date submitTime;

    /** 提交状态（0-待批改，1-已批改） */
    private Integer status;

    /** 学生姓名（非数据库字段） */
    private String studentName;

    /** 学生用户名（非数据库字段） */
    private String username;

    /** 成绩分数（非数据库字段） */
    private BigDecimal score;

    /** 作业标题（非数据库字段） */
    private String assignmentTitle;

    /** 教师评语（非数据库字段，来自grade表） */
    private String comment;
}
