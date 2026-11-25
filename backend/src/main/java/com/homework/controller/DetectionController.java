package com.homework.controller;

import com.homework.common.PageResult;
import com.homework.common.Result;
import com.homework.dto.DetectionDTO;
import com.homework.entity.DetectionReport;
import com.homework.entity.DetectionResult;
import com.homework.entity.DetectionTask;
import com.homework.service.DetectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.util.List;

/**
 * 抄袭检测控制器
 * <p>
 * 处理抄袭检测相关的所有 HTTP 请求，包括：
 * - 发起检测任务：教师选择作业并设置阈值，启动 AI 抄袭检测
 * - 任务管理：查询检测任务列表、任务详情
 * - 结果查询：查看检测结果列表、单个结果详情
 * - 报告管理：生成检测报告、下载报告文件
 * </p>
 * <p>
 * 接口路径前缀：/api/detection
 * 所有接口需要登录认证（通过 LoginInterceptor 拦截器校验 Token）
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/detection")
public class DetectionController {

    @Autowired
    private DetectionService detectionService;

    /**
     * 发起抄袭检测任务
     * <p>
     * 教师选择某个作业，设置相似度阈值后发起检测。
     * 系统会获取该作业的所有提交记录，通过 AI 进行两两比对。
     * 从请求属性中获取当前登录教师的ID。
     * </p>
     *
     * @param dto     检测请求参数（作业ID、相似度阈值）
     * @param request HTTP请求对象（用于获取当前登录用户ID）
     * @return 操作结果
     */
    @PostMapping("/start")
    public Result<Long> startDetection(@RequestBody DetectionDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        log.info("发起抄袭检测: teacherId={}, assignmentId={}, threshold={}", userId, dto.getAssignmentId(), dto.getThreshold());
        int count = detectionService.countSubmissions(dto.getAssignmentId());
        if (count < 2) {
            return Result.error("该作业当前仅有 " + count + " 份提交，至少需要 2 份提交才能进行抄袭检测");
        }
        Long taskId = detectionService.createDetectionTask(userId, dto);
        detectionService.executeDetectionAsync(taskId);
        return Result.success("检测任务已创建，正在后台执行中...", taskId);
    }

    /**
     * 查询检测任务列表（管理员/全局视图）
     * <p>
     * 支持按作业ID和任务状态筛选，分页返回检测任务列表。
     * 每条任务记录包含作业标题和课程名称信息。
     * </p>
     *
     * @param pageNum      当前页码（可选，默认1）
     * @param pageSize     每页条数（可选，默认10）
     * @param assignmentId 作业ID筛选条件（可选）
     * @param status       任务状态筛选条件（可选：0-待执行，1-执行中，2-已完成，3-失败）
     * @return 分页检测任务列表
     */
    @GetMapping("/taskList")
    public Result<PageResult<DetectionTask>> getTaskList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Long assignmentId,
            @RequestParam(required = false) Integer status) {
        PageResult<DetectionTask> pageResult = detectionService.getTaskList(pageNum, pageSize, assignmentId, status);
        return Result.success(pageResult);
    }

    /**
     * 查询当前教师的检测任务列表
     * <p>
     * 只返回当前登录教师发起的检测任务，支持按状态筛选。
     * 从请求属性中获取当前登录教师的ID。
     * </p>
     *
     * @param pageNum  当前页码（可选，默认1）
     * @param pageSize 每页条数（可选，默认10）
     * @param status   任务状态筛选条件（可选）
     * @param request  HTTP请求对象
     * @return 分页检测任务列表
     */
    @GetMapping("/myTaskList")
    public Result<PageResult<DetectionTask>> getMyTaskList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<DetectionTask> pageResult = detectionService.getTaskListByTeacher(userId, pageNum, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 查询检测任务详情
     * <p>
     * 根据任务ID查询检测任务的完整信息，包括关联的作业标题和课程名称。
     * </p>
     *
     * @param id 检测任务ID
     * @return 检测任务详情
     */
    @GetMapping("/task/{id}")
    public Result<DetectionTask> getTaskById(@PathVariable Long id) {
        DetectionTask task = detectionService.getTaskById(id);
        if (task == null) {
            return Result.error("检测任务不存在");
        }
        return Result.success(task);
    }

    /**
     * 查询检测结果列表
     * <p>
     * 根据任务ID查询该检测任务的所有两两比对结果，
     * 包含学生姓名和文件名等关联信息。
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 检测结果列表
     */
    @GetMapping("/results/{taskId}")
    public Result<List<DetectionResult>> getResultsByTaskId(@PathVariable Long taskId) {
        List<DetectionResult> results = detectionService.getResultsByTaskId(taskId);
        return Result.success(results);
    }

    /**
     * 查询检测结果详情
     * <p>
     * 根据结果ID查询单个检测结果的完整信息，
     * 包括相似度、检测类型、详情描述等。
     * </p>
     *
     * @param id 检测结果ID
     * @return 检测结果详情
     */
    @GetMapping("/result/{id}")
    public Result<DetectionResult> getResultDetail(@PathVariable Long id) {
        DetectionResult result = detectionService.getResultDetail(id);
        if (result == null) {
            return Result.error("检测结果不存在");
        }
        return Result.success(result);
    }

    /**
     * 生成检测报告
     * <p>
     * 根据检测任务的结果数据生成文本格式的报告文件，
     * 报告内容包括任务信息、所有比对结果（按相似度降序）、超阈值警告等。
     * 返回生成的报告文件路径。
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 报告文件路径
     */
    @PostMapping("/report/{taskId}")
    public Result<String> generateReport(@PathVariable Long taskId) {
        try {
            String reportPath = detectionService.generateReport(taskId);
            return Result.success("报告生成成功", reportPath);
        } catch (Exception e) {
            log.error("生成检测报告失败: taskId={}, error={}", taskId, e.getMessage(), e);
            return Result.error("报告生成失败：" + e.getMessage());
        }
    }

    /**
     * 下载检测报告文件
     * <p>
     * 根据任务ID查找对应的报告文件，通过 HttpServletResponse 输出文件流，
     * 浏览器会自动触发文件下载。报告文件为 UTF-8 编码的文本文件。
     * </p>
     *
     * @param taskId   检测任务ID
     * @param response HTTP响应对象（用于输出文件流）
     */
    /**
     * 查询检测报告列表
     */
    @GetMapping("/report/list")
    public Result<PageResult<DetectionReport>> getReportList(
            @RequestParam(required = false) Integer pageNum,
            @RequestParam(required = false) Integer pageSize) {
        PageResult<DetectionReport> pageResult = detectionService.getReportList(pageNum, pageSize);
        return Result.success(pageResult);
    }

    @GetMapping("/report/download/{taskId}")
    public void downloadReport(@PathVariable Long taskId, HttpServletResponse response) {
        try {
            // 构建报告文件路径
            String reportPath = "./reports/" + taskId + "_report.txt";
            File reportFile = new File(reportPath);

            if (!reportFile.exists()) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"报告文件不存在，请先生成报告\"}");
                return;
            }

            // 设置响应头，指定文件下载
            String fileName = URLEncoder.encode("抄袭检测报告_" + taskId + ".txt", "UTF-8");
            response.setContentType("text/plain;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            response.setCharacterEncoding("UTF-8");

            // 读取文件内容并写入响应输出流
            try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(reportFile));
                 OutputStream os = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    os.write(buffer, 0, bytesRead);
                }
                os.flush();
            }

            log.info("下载检测报告成功: taskId={}", taskId);
        } catch (Exception e) {
            log.error("下载检测报告失败: taskId={}, error={}", taskId, e.getMessage(), e);
        }
    }
}
