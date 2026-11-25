package com.homework.dto;

import lombok.Data;

/**
 * 作业数据传输对象（用于新增/编辑作业）
 */
@Data
public class AssignmentDTO {

    /** 作业ID（编辑时必传） */
    private Long id;

    /** 作业标题 */
    private String title;

    /** 作业描述/要求 */
    private String description;

    /** 所属课程ID */
    private Long courseId;

    /** 允许提交的文件类型 */
    private String fileType;

    /** 截止时间（格式：yyyy-MM-dd HH:mm:ss） */
    private String deadline;
}
