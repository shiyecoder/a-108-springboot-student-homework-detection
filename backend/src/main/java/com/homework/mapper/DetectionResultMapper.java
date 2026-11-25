package com.homework.mapper;

import com.homework.entity.DetectionResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 抄袭检测结果Mapper接口
 * 对应数据库表：detection_result
 */
@Mapper
public interface DetectionResultMapper {

    /**
     * 根据ID查询检测结果
     */
    DetectionResult findById(Long id);

    /**
     * 根据任务ID查询检测结果列表（关联submission、sys_user获取学生和文件信息）
     */
    List<DetectionResult> findByTaskId(Long taskId);

    /**
     * 新增检测结果
     */
    int insert(DetectionResult r);

    /**
     * 批量新增检测结果
     */
    int batchInsert(List<DetectionResult> list);

    /**
     * 根据任务ID删除检测结果
     */
    int deleteByTaskId(Long taskId);

    /**
     * 获取相似度分布统计（按区间分组）
     */
    List<Map<String, Object>> getSimilarityDistribution(Long taskId);

    /**
     * 获取任务的平均相似度
     */
    Double getAvgSimilarityByTaskId(Long taskId);
}
