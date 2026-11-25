package com.homework.mapper;

import com.homework.entity.DetectionReport;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 抄袭检测报告Mapper接口
 * 对应数据库表：detection_report
 */
@Mapper
public interface DetectionReportMapper {

    /**
     * 根据ID查询检测报告
     */
    DetectionReport findById(Long id);

    /**
     * 根据任务ID查询检测报告
     */
    DetectionReport findByTaskId(Long taskId);

    /**
     * 查询检测报告列表（关联detection_task、assignment获取作业标题）
     */
    List<DetectionReport> findList();

    /**
     * 新增检测报告
     */
    int insert(DetectionReport r);

    /**
     * 根据任务ID删除检测报告
     */
    int deleteByTaskId(Long taskId);
}
