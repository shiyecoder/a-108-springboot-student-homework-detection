package com.homework.mapper;

import com.homework.entity.DetectionTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 抄袭检测任务Mapper接口
 * 对应数据库表：detection_task
 */
@Mapper
public interface DetectionTaskMapper {

    /**
     * 根据ID查询检测任务
     */
    DetectionTask findById(Long id);

    /**
     * 条件查询检测任务列表（关联assignment、course获取作业标题和课程名称）
     */
    List<DetectionTask> findList(@Param("assignmentId") Long assignmentId,
                                 @Param("status") Integer status);

    /**
     * 根据教师ID查询检测任务列表
     */
    List<DetectionTask> findByTeacherId(@Param("teacherId") Long teacherId,
                                        @Param("status") Integer status);

    /**
     * 新增检测任务
     */
    int insert(DetectionTask t);

    /**
     * 更新检测任务
     */
    int update(DetectionTask t);

    /**
     * 统计检测任务总数
     */
    int countTotal();

    /**
     * 根据状态统计检测任务数量
     */
    int countByStatus(Integer status);
}
