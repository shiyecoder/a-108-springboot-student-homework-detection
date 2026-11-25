package com.homework.vo;

import lombok.Data;

/**
 * 系统统计数据视图对象（用于首页仪表盘展示）
 */
@Data
public class StatisticsVO {

    /** 用户总数 */
    private Integer userCount;

    /** 教师数量 */
    private Integer teacherCount;

    /** 学生数量 */
    private Integer studentCount;

    /** 课程数量 */
    private Integer courseCount;

    /** 作业数量 */
    private Integer assignmentCount;

    /** 提交数量 */
    private Integer submissionCount;

    /** 检测任务数量 */
    private Integer detectionCount;
}
