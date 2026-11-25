package com.homework.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.dto.DetectionDTO;
import com.homework.entity.*;
import com.homework.mapper.*;
import com.homework.service.DashScopeService;
import com.homework.service.DetectionService;
import com.homework.util.CodeStructureAnalyzer;
import com.homework.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 抄袭检测服务实现类
 * <p>
 * 实现抄袭检测模块的所有业务逻辑，核心功能是对指定作业的所有提交进行两两比对，
 * 通过调用 DashScopeService 的 AI 能力计算文件相似度，并保存检测结果。
 * </p>
 * <p>
 * 检测流程：
 * 1. 创建检测任务记录（状态：执行中）
 * 2. 获取作业的所有提交记录
 * 3. 读取每个提交文件的内容（根据文件类型截断到合理长度）
 * 4. 对所有提交进行两两配对比较
 * 5. 根据文件类型选择对应的相似度算法（文本/代码/图片）
 * 6. 保存所有比对结果
 * 7. 更新任务状态为"已完成"或"失败"
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class DetectionServiceImpl implements DetectionService {

    @Autowired
    private DetectionTaskMapper detectionTaskMapper;

    @Autowired
    private DetectionResultMapper detectionResultMapper;

    @Autowired
    private DetectionReportMapper detectionReportMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    @Autowired
    private AssignmentMapper assignmentMapper;

    @Autowired
    private DashScopeService dashScopeService;

    @Autowired
    private FileUtil fileUtil;

    /** 文档类文件扩展名集合（读取为文本，截断到 2000 字符） */
    private static final Set<String> DOCUMENT_EXTENSIONS = new HashSet<>(
            Arrays.asList("doc", "docx", "txt", "pdf")
    );

    /** 代码类文件扩展名集合（读取为文本，截断到 3000 字符） */
    private static final Set<String> CODE_EXTENSIONS = new HashSet<>(
            Arrays.asList("java", "py", "c", "cpp", "js", "html", "css")
    );

    /** 图片类文件扩展名集合（使用图片相似度算法） */
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<>(
            Arrays.asList("jpg", "jpeg", "png", "gif", "bmp")
    );

    /** 文档类文件内容最大字符数 */
    private static final int DOCUMENT_MAX_LENGTH = 2000;

    /** 代码类文件内容最大字符数 */
    private static final int CODE_MAX_LENGTH = 3000;

    /** 代码检测：结构特征相似度权重（AST 结构 + 函数调用关系） */
    private static final double CODE_STRUCTURE_WEIGHT = 0.6;

    /** 代码检测：大模型语义相似度权重（深层逻辑等价/重构识别） */
    private static final double CODE_SEMANTIC_WEIGHT = 0.4;

    /** 检测报告保存根目录 */
    private static final String REPORT_BASE_PATH = "./reports/";

    /**
     * 发起抄袭检测任务
     * <p>
     * 完整的检测流程实现：
     * 1. 创建检测任务记录并设置初始状态
     * 2. 获取作业的所有提交记录，校验提交数量
     * 3. 读取每个提交文件的内容
     * 4. 两两配对比较，调用 AI 计算相似度
     * 5. 批量保存检测结果
     * 6. 更新任务状态为完成或失败
     * </p>
     * <p>
     * 特殊处理：
     * - 提交数量为 0 或 1 时，直接标记任务完成（无需比对）
     * - 文件读取失败时跳过该对比较，不影响其他比对
     * - 任何异常都会被捕获，任务状态设为"失败"
     * </p>
     *
     * @param teacherId 发起检测的教师用户ID
     * @param dto       检测请求参数（作业ID、相似度阈值）
     * @return 创建的任务ID
     */
    @Override
    public Long createDetectionTask(Long teacherId, DetectionDTO dto) {
        DetectionTask task = new DetectionTask();
        task.setAssignmentId(dto.getAssignmentId());
        task.setTeacherId(teacherId);
        task.setStatus(Constants.DETECTION_CHECKING);
        task.setThreshold(dto.getThreshold());
        task.setStartTime(new Date());
        task.setCreateTime(new Date());
        detectionTaskMapper.insert(task);

        log.info("创建检测任务成功: taskId={}, assignmentId={}, teacherId={}", task.getId(), dto.getAssignmentId(), teacherId);
        return task.getId();
    }

    /**
     * 异步执行检测任务（在独立线程中运行，不阻塞请求）
     */
    @Async
    @Override
    public void executeDetectionAsync(Long taskId) {
        DetectionTask task = detectionTaskMapper.findById(taskId);
        if (task == null) {
            log.error("异步检测：任务不存在 taskId={}", taskId);
            return;
        }

        try {
            List<Submission> submissions = submissionMapper.findByAssignmentId(task.getAssignmentId());

            if (submissions == null || submissions.size() < 2) {
                log.info("提交数量不足（{}份），无需进行抄袭检测: taskId={}", submissions == null ? 0 : submissions.size(), taskId);
                task.setStatus(Constants.DETECTION_COMPLETED);
                task.setEndTime(new Date());
                detectionTaskMapper.update(task);
                return;
            }

            log.info("开始检测，共 {} 份提交，需要比对 {} 对: taskId={}", submissions.size(), submissions.size() * (submissions.size() - 1) / 2, taskId);

            Map<Long, String> fileContents = new HashMap<>();
            for (Submission submission : submissions) {
                String content = readFileContent(submission);
                fileContents.put(submission.getId(), content);
            }

            List<DetectionResult> results = new ArrayList<>();
            for (int i = 0; i < submissions.size(); i++) {
                for (int j = i + 1; j < submissions.size(); j++) {
                    Submission subA = submissions.get(i);
                    Submission subB = submissions.get(j);

                    try {
                        String contentA = fileContents.get(subA.getId());
                        String contentB = fileContents.get(subB.getId());

                        if (contentA == null || contentA.isEmpty() || contentB == null || contentB.isEmpty()) {
                            log.warn("文件内容为空，跳过比对: subA={}, subB={}", subA.getId(), subB.getId());
                            continue;
                        }

                        String fileExtension = getFileExtension(subA.getFileName());
                        String detectType;
                        double similarity;

                        if (IMAGE_EXTENSIONS.contains(fileExtension)) {
                            detectType = "image";
                            String pathA = fileUtil.getAbsolutePath(subA.getFilePath());
                            String pathB = fileUtil.getAbsolutePath(subB.getFilePath());
                            similarity = dashScopeService.calculateImageSimilarity(pathA, pathB);
                        } else if (CODE_EXTENSIONS.contains(fileExtension)) {
                            detectType = "code";
                            // 结构相似度：AST 结构特征 + 函数调用关系（过滤注释、变量名替换干扰）
                            double structuralSim = CodeStructureAnalyzer.calculateSimilarity(contentA, contentB);
                            // 语义相似度：大模型辅助分析，识别代码重构、逻辑等价变换等深层抄袭
                            double semanticSim = dashScopeService.calculateCodeSimilarity(contentA, contentB);
                            // 加权融合：结构特征 60% + 语义分析 40%
                            similarity = structuralSim * CODE_STRUCTURE_WEIGHT + semanticSim * CODE_SEMANTIC_WEIGHT;
                            log.info("代码检测: subA={}, subB={}, 结构相似度={}, 语义相似度={}, 综合={}",
                                    subA.getId(), subB.getId(), String.format("%.2f", structuralSim),
                                    String.format("%.2f", semanticSim), String.format("%.2f", similarity));
                        } else {
                            detectType = "text";
                            similarity = dashScopeService.calculateTextSimilarity(contentA, contentB);
                        }

                        DetectionResult result = new DetectionResult();
                        result.setTaskId(taskId);
                        result.setSubmissionIdA(subA.getId());
                        result.setSubmissionIdB(subB.getId());
                        result.setSimilarity(BigDecimal.valueOf(similarity).setScale(2, RoundingMode.HALF_UP));
                        result.setDetectType(detectType);
                        result.setDetail("学生[" + (subA.getStudentName() != null ? subA.getStudentName() : subA.getStudentId())
                                + "] 与 学生[" + (subB.getStudentName() != null ? subB.getStudentName() : subB.getStudentId())
                                + "] 的" + getDetectTypeLabel(detectType) + "相似度为 " + String.format("%.2f", similarity) + "%");
                        results.add(result);

                        log.info("比对完成: subA={}, subB={}, type={}, similarity={}", subA.getId(), subB.getId(), detectType, similarity);
                    } catch (Exception e) {
                        log.error("比对异常: subA={}, subB={}, error={}", subA.getId(), subB.getId(), e.getMessage(), e);
                    }
                }
            }

            if (!results.isEmpty()) {
                detectionResultMapper.batchInsert(results);
                log.info("检测结果保存成功: taskId={}, resultCount={}", taskId, results.size());
            }

            task.setStatus(Constants.DETECTION_COMPLETED);
            task.setEndTime(new Date());
            detectionTaskMapper.update(task);

            log.info("检测任务完成: taskId={}", taskId);

            try {
                generateReport(taskId);
                log.info("自动生成检测报告成功: taskId={}", taskId);
            } catch (Exception e) {
                log.error("自动生成检测报告失败: taskId={}, error={}", taskId, e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("检测任务执行失败: taskId={}, error={}", taskId, e.getMessage(), e);
            task.setStatus(Constants.DETECTION_FAILED);
            task.setEndTime(new Date());
            detectionTaskMapper.update(task);
        }
    }

    /**
     * 分页查询检测任务列表（管理员/全局视图）
     * <p>
     * 使用 PageHelper 进行分页，支持按作业ID和任务状态筛选。
     * </p>
     *
     * @param pageNum      当前页码
     * @param pageSize     每页条数
     * @param assignmentId 作业ID筛选条件（可选）
     * @param status       任务状态筛选条件（可选）
     * @return 分页检测任务列表
     */
    @Override
    public PageResult<DetectionTask> getTaskList(Integer pageNum, Integer pageSize, Long assignmentId, Integer status) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<DetectionTask> list = detectionTaskMapper.findList(assignmentId, status);
        PageInfo<DetectionTask> pageInfo = new PageInfo<>(list);

        PageResult<DetectionTask> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 分页查询当前教师的检测任务列表
     * <p>
     * 只查询指定教师发起的检测任务，使用 PageHelper 进行分页。
     * </p>
     *
     * @param teacherId 教师用户ID
     * @param pageNum   当前页码
     * @param pageSize  每页条数
     * @param status    任务状态筛选条件（可选）
     * @return 分页检测任务列表
     */
    @Override
    public PageResult<DetectionTask> getTaskListByTeacher(Long teacherId, Integer pageNum, Integer pageSize, Integer status) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<DetectionTask> list = detectionTaskMapper.findByTeacherId(teacherId, status);
        PageInfo<DetectionTask> pageInfo = new PageInfo<>(list);

        PageResult<DetectionTask> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据ID查询检测任务详情
     *
     * @param id 检测任务ID
     * @return 检测任务详情
     */
    @Override
    public DetectionTask getTaskById(Long id) {
        return detectionTaskMapper.findById(id);
    }

    /**
     * 根据任务ID查询检测结果列表
     * <p>
     * 返回指定任务的所有两两比对结果，包含学生姓名和文件名等关联信息。
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 检测结果列表
     */
    @Override
    public List<DetectionResult> getResultsByTaskId(Long taskId) {
        return detectionResultMapper.findByTaskId(taskId);
    }

    /**
     * 根据ID查询检测结果详情
     *
     * @param resultId 检测结果ID
     * @return 检测结果详情
     */
    @Override
    public DetectionResult getResultDetail(Long resultId) {
        DetectionResult result = detectionResultMapper.findById(resultId);
        if (result != null) {
            try {
                Submission subA = submissionMapper.findById(result.getSubmissionIdA());
                Submission subB = submissionMapper.findById(result.getSubmissionIdB());
                if (subA != null) {
                    result.setContentA(readFileContent(subA));
                }
                if (subB != null) {
                    result.setContentB(readFileContent(subB));
                }
            } catch (Exception e) {
                log.warn("读取对比文件内容失败: resultId={}, error={}", resultId, e.getMessage());
            }
        }
        return result;
    }

    /**
     * 生成检测报告
     * <p>
     * 生成流程：
     * 1. 查询检测任务信息和关联的作业信息
     * 2. 查询该任务的所有检测结果
     * 3. 按相似度从高到低排序
     * 4. 生成格式化的文本报告内容
     * 5. 将报告保存到磁盘文件
     * 6. 在数据库中创建 DetectionReport 记录
     * </p>
     *
     * @param taskId 检测任务ID
     * @return 报告文件的存储路径
     */
    @Override
    public String generateReport(Long taskId) {
        // 1. 查询检测任务信息
        DetectionTask task = detectionTaskMapper.findById(taskId);
        if (task == null) {
            throw new RuntimeException("检测任务不存在: taskId=" + taskId);
        }

        // 查询关联的作业信息
        Assignment assignment = assignmentMapper.findById(task.getAssignmentId());
        String assignmentTitle = assignment != null ? assignment.getTitle() : "未知作业";

        // 2. 查询检测结果并按相似度降序排序
        List<DetectionResult> results = detectionResultMapper.findByTaskId(taskId);
        results.sort((a, b) -> b.getSimilarity().compareTo(a.getSimilarity()));

        // 3. 生成报告文本内容
        StringBuilder reportContent = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        reportContent.append("========================================\n");
        reportContent.append("        抄袭检测报告\n");
        reportContent.append("========================================\n\n");

        reportContent.append("【基本信息】\n");
        reportContent.append("任务ID：").append(task.getId()).append("\n");
        reportContent.append("作业名称：").append(assignmentTitle).append("\n");
        reportContent.append("相似度阈值：").append(task.getThreshold()).append("%\n");
        reportContent.append("检测开始时间：").append(task.getStartTime() != null ? sdf.format(task.getStartTime()) : "未知").append("\n");
        reportContent.append("检测结束时间：").append(task.getEndTime() != null ? sdf.format(task.getEndTime()) : "未知").append("\n");
        reportContent.append("检测状态：").append(getStatusLabel(task.getStatus())).append("\n");
        reportContent.append("比对结果数量：").append(results.size()).append("\n\n");

        reportContent.append("========================================\n");
        reportContent.append("        检测结果详情（按相似度降序）\n");
        reportContent.append("========================================\n\n");

        if (results.isEmpty()) {
            reportContent.append("暂无检测结果。\n");
        } else {
            int index = 1;
            for (DetectionResult result : results) {
                reportContent.append("--- 第 ").append(index++).append(" 对 ---\n");
                reportContent.append("学生A：").append(result.getStudentNameA() != null ? result.getStudentNameA() : "ID:" + result.getSubmissionIdA()).append("\n");
                reportContent.append("学生B：").append(result.getStudentNameB() != null ? result.getStudentNameB() : "ID:" + result.getSubmissionIdB()).append("\n");
                reportContent.append("文件A：").append(result.getFileNameA() != null ? result.getFileNameA() : "未知").append("\n");
                reportContent.append("文件B：").append(result.getFileNameB() != null ? result.getFileNameB() : "未知").append("\n");
                reportContent.append("检测类型：").append(getDetectTypeLabel(result.getDetectType())).append("\n");
                reportContent.append("相似度：").append(result.getSimilarity()).append("%\n");

                // 标记是否超过阈值
                if (task.getThreshold() != null && result.getSimilarity().compareTo(task.getThreshold()) >= 0) {
                    reportContent.append("⚠ 警告：相似度超过阈值，疑似抄袭！\n");
                }

                reportContent.append("详情：").append(result.getDetail() != null ? result.getDetail() : "无").append("\n\n");
            }
        }

        reportContent.append("========================================\n");
        reportContent.append("        报告生成时间：").append(sdf.format(new Date())).append("\n");
        reportContent.append("========================================\n");

        // 4. 保存报告文件到磁盘
        String reportFileName = taskId + "_report.txt";
        String reportPath = REPORT_BASE_PATH + reportFileName;

        try {
            File reportDir = new File(REPORT_BASE_PATH);
            if (!reportDir.exists()) {
                boolean created = reportDir.mkdirs();
                if (!created) {
                    log.error("创建报告目录失败: {}", REPORT_BASE_PATH);
                    throw new RuntimeException("创建报告目录失败");
                }
            }

            try (BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(reportPath), StandardCharsets.UTF_8))) {
                writer.write(reportContent.toString());
            }

            log.info("检测报告生成成功: taskId={}, path={}", taskId, reportPath);
        } catch (IOException e) {
            log.error("保存检测报告失败: taskId={}, error={}", taskId, e.getMessage(), e);
            throw new RuntimeException("保存检测报告失败：" + e.getMessage());
        }

        // 5. 在数据库中创建报告记录（先检查是否已存在）
        DetectionReport existingReport = detectionReportMapper.findByTaskId(taskId);
        if (existingReport != null) {
            // 已存在报告记录，删除旧记录后重新创建
            detectionReportMapper.deleteByTaskId(taskId);
        }

        DetectionReport report = new DetectionReport();
        report.setTaskId(taskId);
        report.setReportPath(reportPath);
        report.setCreateTime(new Date());
        detectionReportMapper.insert(report);

        return reportPath;
    }

    /**
     * 读取提交文件的内容
     * <p>
     * 根据文件类型和扩展名读取文件内容：
     * - 文档类文件（.doc, .docx, .txt, .pdf）：读取为 UTF-8 文本，截断到 2000 字符
     * - 代码类文件（.java, .py, .c, .cpp, .js, .html, .css）：读取为 UTF-8 文本，截断到 3000 字符
     * - 图片类文件（.jpg, .png, .gif, .bmp）：返回文件路径标识（实际比对时使用图片相似度算法）
     * </p>
     *
     * @param submission 提交记录
     * @return 文件内容字符串，读取失败时返回 null
     */
    private String readFileContent(Submission submission) {
        try {
            if (submission.getFilePath() == null || submission.getFilePath().isEmpty()) {
                log.warn("提交记录文件路径为空: submissionId={}", submission.getId());
                return null;
            }

            String absolutePath = fileUtil.getAbsolutePath(submission.getFilePath());
            if (absolutePath == null) {
                return null;
            }

            File file = new File(absolutePath);
            if (!file.exists()) {
                log.warn("提交文件不存在: path={}", absolutePath);
                return null;
            }

            String extension = getFileExtension(submission.getFileName());

            // 图片类文件返回路径标识，实际比对时使用图片相似度算法
            if (IMAGE_EXTENSIONS.contains(extension)) {
                return "IMAGE:" + absolutePath;
            }

            // 文本类文件读取内容
            int maxLength;
            if (CODE_EXTENSIONS.contains(extension)) {
                maxLength = CODE_MAX_LENGTH;
            } else {
                maxLength = DOCUMENT_MAX_LENGTH;
            }

            String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);

            // 截断到最大长度
            if (content.length() > maxLength) {
                content = content.substring(0, maxLength);
            }

            return content;
        } catch (Exception e) {
            log.error("读取提交文件失败: submissionId={}, error={}", submission.getId(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 获取文件扩展名（小写）
     *
     * @param fileName 文件名
     * @return 小写的文件扩展名（不含点号），无扩展名时返回空字符串
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 获取检测类型的中文标签
     *
     * @param detectType 检测类型标识（text/code/image）
     * @return 中文标签
     */
    private String getDetectTypeLabel(String detectType) {
        if (detectType == null) {
            return "未知";
        }
        switch (detectType) {
            case "text":
                return "文本";
            case "code":
                return "代码";
            case "image":
                return "图片";
            default:
                return "未知";
        }
    }

    /**
     * 获取任务状态的中文标签
     *
     * @param status 任务状态码
     * @return 中文标签
     */
    @Override
    public PageResult<DetectionReport> getReportList(Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<DetectionReport> list = detectionReportMapper.findList();
        PageInfo<DetectionReport> pageInfo = new PageInfo<>(list);

        PageResult<DetectionReport> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    @Override
    public int countSubmissions(Long assignmentId) {
        List<Submission> submissions = submissionMapper.findByAssignmentId(assignmentId);
        return submissions == null ? 0 : submissions.size();
    }

    private String getStatusLabel(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case 0:
                return "待执行";
            case 1:
                return "执行中";
            case 2:
                return "已完成";
            case 3:
                return "失败";
            default:
                return "未知";
        }
    }
}
