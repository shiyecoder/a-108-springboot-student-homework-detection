package com.homework.service;

import com.homework.common.PageResult;
import com.homework.dto.DetectionDTO;
import com.homework.entity.DetectionReport;
import com.homework.entity.DetectionResult;
import com.homework.entity.DetectionTask;

import java.util.List;

/**
 * 抄袭检测服务接口
 * <p>
 * 定义抄袭检测模块的所有业务操作，包括：
 * - 发起检测任务：对指定作业的所有提交进行两两比对
 * - 检测任务管理：查询任务列表、任务详情
 * - 检测结果查询：查看任务的所有比对结果、单个结果详情
 * - 报告生成：生成并保存检测报告文件
 * </p>
 * <p>
 * 检测流程说明：
 * 1. 教师选择某个作业，设置相似度阈值，发起检测任务
 * 2. 系统获取该作业的所有提交记录，读取文件内容
 * 3. 根据文件类型（文档/代码/图片）选择对应的 AI 相似度算法
 * 4. 对所有提交进行两两比对，记录每对的相似度和详情
 * 5. 检测完成后更新任务状态，教师可查看结果和生成报告
 * </p>
 *
 * @author homework
 */
public interface DetectionService {

    /**
     * 创建检测任务（同步，立即返回任务ID）
     *
     * @param teacherId 发起检测的教师用户ID
     * @param dto       检测请求参数（作业ID、相似度阈值）
     * @return 创建的任务ID
     */
    Long createDetectionTask(Long teacherId, DetectionDTO dto);

    /**
     * 异步执行检测任务
     *
     * @param taskId 检测任务ID
     */
    void executeDetectionAsync(Long taskId);

    /**
     * 分页查询检测任务列表（管理员/全局视图）
     * <p>
     * 支持按作业ID和任务状态筛选，返回包含作业标题和课程名称的任务列表。
     * </p>
     *
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param assignmentId 作业ID（可选，为 null 时查询所有）
     * @param status       任务状态（可选，为 null 时查询所有）
     * @return 分页检测任务列表
     */
    PageResult<DetectionTask> getTaskList(Integer pageNum, Integer pageSize, Long assignmentId, Integer status);

    /**
     * 分页查询当前教师的检测任务列表
     * <p>
     * 只查询指定教师发起的检测任务，支持按状态筛选。
     * </p>
     *
     * @param teacherId 教师用户ID
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param status    任务状态（可选）
     * @return 分页检测任务列表
     */
    PageResult<DetectionTask> getTaskListByTeacher(Long teacherId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 根据ID查询检测任务详情
     * <p>
     * 返回检测任务的完整信息，包括关联的作业标题和课程名称。
     * </p>
     *
     * @param id 检测任务ID
     * @return 检测任务详情，不存在时返回 null
     */
    DetectionTask getTaskById(Long id);

    /**
     * 根据任务ID查询检测结果列表
     * <p>
     * 返回指定检测任务的所有两两比对结果，包含学生姓名和文件名信息。
     * 结果按相似度从高到低排序。
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 检测结果列表
     */
    List<DetectionResult> getResultsByTaskId(Long taskId);

    /**
     * 根据ID查询检测结果详情
     * <p>
     * 返回单个检测结果的完整信息，包括相似度、检测类型、详情描述等。
     * </p>
     *
     * @param resultId 检测结果ID
     * @return 检测结果详情，不存在时返回 null
     */
    DetectionResult getResultDetail(Long resultId);

    /**
     * 生成检测报告
     * <p>
     * 根据检测任务的结果数据生成文本格式的报告文件：
     * 1. 查询任务信息和所有检测结果
     * 2. 按相似度从高到低排序，生成报告文本
     * 3. 保存报告文件到磁盘
     * 4. 在数据库中创建 DetectionReport 记录
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 生成的报告文件路径
     */
    String generateReport(Long taskId);

    /**
     * 分页查询检测报告列表
     */
    PageResult<DetectionReport> getReportList(Integer pageNum, Integer pageSize);

    /**
     * 统计指定作业的提交数量
     *
     * @param assignmentId 作业ID
     * @return 提交数量
     */
    int countSubmissions(Long assignmentId);
}
