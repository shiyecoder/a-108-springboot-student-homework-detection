package com.homework.entity;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 抄袭检测结果实体类
 * 对应数据库表：detection_result
 */
@Data
public class DetectionResult {

    /** 检测结果主键ID */
    private Long id;

    /** 检测任务ID（关联detection_task表） */
    private Long taskId;

    /** 提交记录A的ID（关联submission表） */
    private Long submissionIdA;

    /** 提交记录B的ID（关联submission表） */
    private Long submissionIdB;

    /** 相似度（0-100的百分比值） */
    private BigDecimal similarity;

    /** 相似度详情（JSON格式存储详细对比信息） */
    private String detail;

    /** 检测类型（如：text-文本比对，code-代码比对） */
    private String detectType;

    /** 学生A姓名（非数据库字段） */
    private String studentNameA;

    /** 学生B姓名（非数据库字段） */
    private String studentNameB;

    /** 文件A名称（非数据库字段） */
    private String fileNameA;

    /** 文件B名称（非数据库字段） */
    private String fileNameB;

    /** 文件A内容预览（非数据库字段，用于对比展示） */
    private String contentA;

    /** 文件B内容预览（非数据库字段，用于对比展示） */
    private String contentB;
}
