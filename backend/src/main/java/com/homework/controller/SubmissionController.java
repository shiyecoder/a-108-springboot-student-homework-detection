package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.entity.Submission;
import com.homework.service.SubmissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Map;

/**
 * 作业提交管理控制器
 * <p>
 * 处理作业提交相关的所有HTTP请求，包括：
 * - 学生操作：提交作业文件、查看自己的提交记录
 * - 教师操作：查看某个作业的所有提交记录、下载学生提交的文件
 * - 通用操作：查看提交详情
 * </p>
 * <p>
 * 文件上传由 FileController 统一处理，此控制器仅接收文件路径信息。
 * 文件下载通过读取服务器本地文件并写入 HttpServletResponse 输出流实现。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/submission")
public class SubmissionController {

    @Autowired
    private SubmissionService submissionService;

    /**
     * 根据作业ID查看提交记录列表（教师视图）
     * <p>
     * 教师查看某个作业的所有学生提交记录，包含学生姓名和提交状态。
     * </p>
     *
     * @param assignmentId 作业ID
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @return 分页提交记录列表
     */
    @GetMapping("/list/{assignmentId}")
    public Result<PageResult<Submission>> getSubmissionsByAssignment(
            @PathVariable Long assignmentId,
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        PageResult<Submission> pageResult = submissionService.getSubmissionsByAssignment(assignmentId, pageNum, pageSize);
        return Result.success(pageResult);
    }

    /**
     * 学生查看自己的提交记录列表
     * <p>
     * 从请求属性中获取当前登录学生的ID，查询该学生的所有提交记录。
     * 支持按作业ID筛选特定作业的提交记录。
     * </p>
     *
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param assignmentId 作业ID（精确查询，可选）
     * @param request      HTTP请求对象
     * @return 分页提交记录列表
     */
    @GetMapping("/myList")
    public Result<PageResult<Submission>> getMySubmissions(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Long assignmentId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<Submission> pageResult = submissionService.getSubmissionsByStudent(userId, pageNum, pageSize, assignmentId);
        return Result.success(pageResult);
    }

    /**
     * 根据ID查询提交记录详情
     *
     * @param id 提交记录ID
     * @return 提交记录详情
     */
    @GetMapping("/{id}")
    public Result<Submission> getSubmissionById(@PathVariable Long id) {
        Submission submission = submissionService.getSubmissionById(id);
        return Result.success(submission);
    }

    /**
     * 学生提交作业
     * <p>
     * 从请求属性中获取当前登录学生的ID，从请求体中获取作业ID和文件信息。
     * 文件应先通过 FileController 的上传接口上传到服务器，然后将返回的文件路径传入此接口。
     * </p>
     * <p>
     * 请求体参数：
     * - assignmentId: 作业ID
     * - filePath: 文件存储路径（由文件上传接口返回）
     * - fileName: 文件原始名称
     * - fileType: 文件类型
     * </p>
     *
     * @param body    请求体参数
     * @param request HTTP请求对象
     * @return 操作结果
     */
    @PostMapping("/submit")
    public Result<Void> submitAssignment(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        Long assignmentId = Long.valueOf(body.get("assignmentId").toString());
        String filePath = (String) body.get("filePath");
        String fileName = (String) body.get("fileName");
        String fileType = (String) body.get("fileType");

        if (assignmentId == null) {
            return Result.error("作业ID不能为空");
        }
        if (filePath == null || filePath.trim().isEmpty()) {
            return Result.error("文件路径不能为空，请先上传文件");
        }

        submissionService.submitAssignment(userId, assignmentId, filePath, fileName, fileType);
        return Result.success();
    }

    /**
     * 下载学生提交的作业文件
     * <p>
     * 根据提交记录ID获取文件内容，设置响应头为文件下载模式，
     * 将文件字节流写入 HttpServletResponse 输出流。
     * </p>
     *
     * @param id       提交记录ID
     * @param response HTTP响应对象
     */
    @GetMapping("/download/{id}")
    public void downloadSubmissionFile(@PathVariable Long id, HttpServletResponse response) {
        try {
            // 获取提交记录信息（用于设置下载文件名）
            Submission submission = submissionService.getSubmissionById(id);

            // 获取文件字节内容
            byte[] fileBytes = submissionService.downloadSubmissionFile(id);

            // 设置响应头：文件下载
            String fileName = submission.getFileName() != null ? submission.getFileName() : "download";
            String encodedFileName = URLEncoder.encode(fileName, "UTF-8");
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment; filename=" + encodedFileName);
            response.setContentLength(fileBytes.length);

            // 将文件内容写入响应输出流
            OutputStream outputStream = response.getOutputStream();
            outputStream.write(fileBytes);
            outputStream.flush();
        } catch (IOException e) {
            log.error("文件下载失败: submissionId={}, error={}", id, e.getMessage(), e);
            throw new RuntimeException("文件下载失败：" + e.getMessage());
        }
    }

    /**
     * 批量下载某次作业的所有提交文件（ZIP打包）
     */
    @GetMapping("/batchDownload/{assignmentId}")
    public void batchDownloadSubmissions(@PathVariable Long assignmentId, HttpServletResponse response) {
        try {
            response.setContentType("application/zip");
            String fileName = URLEncoder.encode("作业提交文件_" + assignmentId + ".zip", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            submissionService.batchDownload(assignmentId, response.getOutputStream());
        } catch (IOException e) {
            log.error("批量下载失败: assignmentId={}, error={}", assignmentId, e.getMessage(), e);
            throw new RuntimeException("批量下载失败：" + e.getMessage());
        }
    }
}
