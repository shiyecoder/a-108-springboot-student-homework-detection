package com.homework.dto;

import lombok.Data;

/**
 * 课程数据传输对象（用于新增/编辑课程）
 */
@Data
public class CourseDTO {

    /** 课程ID（编辑时必传） */
    private Long id;

    /** 课程名称 */
    private String courseName;

    /** 课程描述 */
    private String description;

    /** 学期 */
    private String semester;
}
