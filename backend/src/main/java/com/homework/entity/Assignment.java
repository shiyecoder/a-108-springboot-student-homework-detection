package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 作业实体类
 * 对应数据库表：assignment
 */
@Data
public class Assignment {

    /** 作业主键ID */
    private Long id;

    /** 作业标题 */
    private String title;

    /** 作业描述/要求 */
    private String description;

    /** 所属课程ID（关联course表） */
    private Long courseId;

    /** 允许提交的文件类型（如：pdf,docx,zip） */
    private String fileType;

    /** 截止时间 */
    private Date deadline;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 所属课程名称（非数据库字段） */
    private String courseName;

    /** 已提交人数（非数据库字段） */
    private Integer submitCount;

    /** 应提交总人数（非数据库字段） */
    private Integer totalCount;

    /** 学生提交状态（非数据库字段，0-未提交，1-已提交，2-已批改） */
    private Integer submitStatus;
}
