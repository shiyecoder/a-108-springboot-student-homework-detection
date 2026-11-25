package com.homework.service;

import com.homework.common.PageResult;
import com.homework.entity.Submission;

/**
 * 作业提交管理服务接口
 * <p>
 * 定义作业提交模块的所有业务操作，包括：
 * - 学生操作：提交作业文件、查看自己的提交记录
 * - 教师操作：查看某个作业的所有提交记录、下载学生提交的文件
 * - 通用操作：查看提交详情
 * </p>
 * <p>
 * 提交状态说明：
 * - 0：待批改（学生已提交，等待教师批改）
 * - 1：已批改（教师已完成评分）
 * </p>
 *
 * @author homework
 */
public interface SubmissionService {

    /**
     * 根据作业ID分页查询提交记录列表
     * <p>
     * 教师查看某个作业的所有学生提交记录，包含学生姓名和用户名信息。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @return 分页提交记录列表
     */
    PageResult<Submission> getSubmissionsByAssignment(Long assignmentId, Integer pageNum, Integer pageSize);

    /**
     * 根据学生ID分页查询提交记录列表
     * <p>
     * 学生查看自己的所有提交记录，支持按作业ID筛选。
     * 每条记录包含作业标题信息。
     * </p>
     *
     * @param studentId    学生用户ID
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param assignmentId 作业ID（精确查询，可选）
     * @return 分页提交记录列表
     */
    PageResult<Submission> getSubmissionsByStudent(Long studentId, Integer pageNum, Integer pageSize, Long assignmentId);

    /**
     * 根据ID查询提交记录详情
     *
     * @param id 提交记录ID
     * @return 提交记录实体对象
     */
    Submission getSubmissionById(Long id);

    /**
     * 学生提交作业
     * <p>
     * 处理流程：
     * 1. 检查该学生是否已提交过此作业
     * 2. 如果已提交过，则更新提交记录（重新提交）
     * 3. 如果未提交过，则新增提交记录
     * 4. 检查是否超过截止时间，如果超过则标记为迟交
     * </p>
     *
     * @param studentId    学生用户ID
     * @param assignmentId 作业ID
     * @param filePath     提交文件的存储路径
     * @param fileName     提交文件的原始名称
     * @param fileType     提交文件的类型
     */
    void submitAssignment(Long studentId, Long assignmentId, String filePath, String fileName, String fileType);

    /**
     * 下载学生提交的作业文件
     * <p>
     * 根据提交记录ID获取文件路径，读取文件内容并返回字节数组。
     * 用于教师下载学生提交的作业文件进行查看和批改。
     * </p>
     *
     * @param submissionId 提交记录ID
     * @return 文件内容的字节数组
     */
    byte[] downloadSubmissionFile(Long submissionId);

    /** 批量下载某次作业的所有提交文件 */
    void batchDownload(Long assignmentId, java.io.OutputStream outputStream);
}
