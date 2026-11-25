package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 抄袭检测任务实体类
 * 对应数据库表：detection_task
 */
@Data
public class DetectionTask {

    /** 检测任务主键ID */
    private Long id;

    /** 作业ID（关联assignment表） */
    private Long assignmentId;

    /** 发起检测的教师ID（关联sys_user表） */
    private Long teacherId;

    /** 任务状态（0-待执行，1-执行中，2-已完成，3-失败） */
    private Integer status;

    /** 相似度阈值（超过此值判定为疑似抄袭） */
    private BigDecimal threshold;

    /** 检测开始时间 */
    private Date startTime;

    /** 检测结束时间 */
    private Date endTime;

    /** 创建时间 */
    private Date createTime;

    /** 作业标题（非数据库字段） */
    private String assignmentTitle;

    /** 课程名称（非数据库字段） */
    private String courseName;

    /** 检测结果数量（非数据库字段） */
    private Integer resultCount;
}
