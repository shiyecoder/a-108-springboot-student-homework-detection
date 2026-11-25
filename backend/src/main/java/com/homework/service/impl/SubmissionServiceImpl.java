package com.homework.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.entity.Assignment;
import com.homework.entity.Submission;
import com.homework.mapper.AssignmentMapper;
import com.homework.mapper.SubmissionMapper;
import com.homework.service.SubmissionService;
import com.homework.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * 作业提交管理服务实现类
 * <p>
 * 实现作业提交模块的所有业务逻辑，包括提交作业、查询提交记录和下载文件。
 * 提交作业时会自动检测是否为重复提交（更新已有记录）以及是否超过截止时间。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class SubmissionServiceImpl implements SubmissionService {

    @Autowired
    private SubmissionMapper submissionMapper;

    @Autowired
    private AssignmentMapper assignmentMapper;

    @Autowired
    private FileUtil fileUtil;

    /**
     * 根据作业ID分页查询提交记录列表
     */
    @Override
    public PageResult<Submission> getSubmissionsByAssignment(Long assignmentId, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Submission> list = submissionMapper.findByAssignmentId(assignmentId);
        PageInfo<Submission> pageInfo = new PageInfo<>(list);

        PageResult<Submission> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据学生ID分页查询提交记录列表
     */
    @Override
    public PageResult<Submission> getSubmissionsByStudent(Long studentId, Integer pageNum, Integer pageSize, Long assignmentId) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Submission> list = submissionMapper.findByStudentId(studentId, assignmentId);
        PageInfo<Submission> pageInfo = new PageInfo<>(list);

        PageResult<Submission> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据ID查询提交记录详情
     */
    @Override
    public Submission getSubmissionById(Long id) {
        Submission submission = submissionMapper.findById(id);
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }
        return submission;
    }

    /**
     * 学生提交作业
     * <p>
     * 处理流程：
     * 1. 查询作业信息，获取截止时间
     * 2. 查询该学生是否已提交过此作业
     * 3. 如果已提交过，则更新提交记录（覆盖文件信息和提交时间）
     * 4. 如果未提交过，则新增提交记录
     * 5. 提交状态默认为 0（待批改）
     * </p>
     */
    @Override
    public void submitAssignment(Long studentId, Long assignmentId, String filePath, String fileName, String fileType) {
        // 查询作业信息
        Assignment assignment = assignmentMapper.findById(assignmentId);
        if (assignment == null) {
            throw new RuntimeException("作业不存在");
        }

        // 检查是否超过截止时间
        Date now = new Date();
        if (assignment.getDeadline() != null && now.after(assignment.getDeadline())) {
            log.warn("学生迟交作业: studentId={}, assignmentId={}", studentId, assignmentId);
        }

        // 查询是否已有提交记录
        Submission existing = submissionMapper.findByAssignmentAndStudent(assignmentId, studentId);

        if (existing != null) {
            if (existing.getStatus() != null && existing.getStatus() == Constants.SUBMISSION_GRADED) {
                throw new RuntimeException("该作业已批改，不允许重新提交");
            }
            existing.setFilePath(filePath);
            existing.setFileName(fileName);
            existing.setFileType(fileType);
            existing.setSubmitTime(now);
            existing.setStatus(0);
            submissionMapper.update(existing);
            log.info("学生重新提交作业: studentId={}, assignmentId={}", studentId, assignmentId);
        } else {
            // 首次提交，新增提交记录
            Submission submission = new Submission();
            submission.setAssignmentId(assignmentId);
            submission.setStudentId(studentId);
            submission.setFilePath(filePath);
            submission.setFileName(fileName);
            submission.setFileType(fileType);
            submission.setSubmitTime(now);
            submission.setStatus(0);
            submissionMapper.insert(submission);
            log.info("学生提交作业成功: studentId={}, assignmentId={}", studentId, assignmentId);
        }
    }

    /**
     * 下载学生提交的作业文件
     * <p>
     * 根据提交记录获取文件的相对路径，转换为绝对路径后读取文件内容。
     * </p>
     */
    @Override
    public byte[] downloadSubmissionFile(Long submissionId) {
        Submission submission = submissionMapper.findById(submissionId);
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }

        // 获取文件绝对路径
        String absolutePath = fileUtil.getAbsolutePath(submission.getFilePath());
        if (absolutePath == null) {
            throw new RuntimeException("文件路径为空");
        }

        File file = new File(absolutePath);
        if (!file.exists()) {
            throw new RuntimeException("文件不存在，可能已被删除");
        }

        // 读取文件内容为字节数组
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] bytes = new byte[(int) file.length()];
            fis.read(bytes);
            return bytes;
        } catch (IOException e) {
            log.error("读取文件失败: path={}, error={}", absolutePath, e.getMessage(), e);
            throw new RuntimeException("文件读取失败：" + e.getMessage());
        }
    }

    /**
     * 批量下载某次作业的所有提交文件（ZIP打包）
     */
    @Override
    public void batchDownload(Long assignmentId, java.io.OutputStream outputStream) {
        List<Submission> submissions = submissionMapper.findByAssignmentId(assignmentId);

        try (java.util.zip.ZipOutputStream zos = new java.util.zip.ZipOutputStream(outputStream)) {
            for (Submission submission : submissions) {
                if (submission.getFilePath() == null || submission.getFilePath().isEmpty()) {
                    continue;
                }
                String absolutePath = fileUtil.getAbsolutePath(submission.getFilePath());
                if (absolutePath == null) continue;

                File file = new File(absolutePath);
                if (!file.exists()) continue;

                String entryName = (submission.getStudentName() != null ? submission.getStudentName() : "student_" + submission.getStudentId())
                        + "_" + (submission.getFileName() != null ? submission.getFileName() : file.getName());

                zos.putNextEntry(new java.util.zip.ZipEntry(entryName));
                try (FileInputStream fis = new FileInputStream(file)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        zos.write(buffer, 0, bytesRead);
                    }
                }
                zos.closeEntry();
            }
            zos.flush();
        } catch (IOException e) {
            log.error("批量打包下载失败: assignmentId={}, error={}", assignmentId, e.getMessage(), e);
            throw new RuntimeException("批量下载失败：" + e.getMessage());
        }
    }
}
