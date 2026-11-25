package com.homework.entity;

import lombok.Data;
import java.util.Date;

/**
 * 抄袭检测报告实体类
 * 对应数据库表：detection_report
 */
@Data
public class DetectionReport {

    /** 报告主键ID */
    private Long id;

    /** 检测任务ID（关联detection_task表） */
    private Long taskId;

    /** 报告文件存储路径 */
    private String reportPath;

    /** 创建时间 */
    private Date createTime;

    /** 作业标题（非数据库字段） */
    private String assignmentTitle;
}
