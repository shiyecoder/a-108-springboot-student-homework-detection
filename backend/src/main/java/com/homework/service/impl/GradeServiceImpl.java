package com.homework.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.homework.common.Constants;
import com.homework.common.PageResult;
import com.homework.dto.GradeDTO;
import com.homework.entity.Grade;
import com.homework.entity.Submission;
import com.homework.mapper.GradeMapper;
import com.homework.mapper.SubmissionMapper;
import com.homework.service.GradeService;
import com.homework.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 成绩管理服务实现类
 * <p>
 * 实现成绩模块的所有业务逻辑，包括批改评分、成绩查询、统计分析和Excel导出。
 * 批改评分时会同步更新提交记录的状态为"已批改"。
 * Excel导出使用 Apache POI 的 XSSFWorkbook（.xlsx 格式）。
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class GradeServiceImpl implements GradeService {

    @Autowired
    private GradeMapper gradeMapper;

    @Autowired
    private SubmissionMapper submissionMapper;

    /**
     * 根据作业ID分页查询成绩列表
     */
    @Override
    public PageResult<Grade> getGradesByAssignment(Long assignmentId, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Grade> list = gradeMapper.findByAssignmentId(assignmentId);
        PageInfo<Grade> pageInfo = new PageInfo<>(list);

        PageResult<Grade> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 根据学生ID分页查询成绩列表
     */
    @Override
    public PageResult<Grade> getGradesByStudent(Long studentId, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null ? Constants.DEFAULT_PAGE_NUM : pageNum;
        pageSize = pageSize == null ? Constants.DEFAULT_PAGE_SIZE : pageSize;
        PageHelper.startPage(pageNum, pageSize);

        List<Grade> list = gradeMapper.findByStudentId(studentId);
        PageInfo<Grade> pageInfo = new PageInfo<>(list);

        PageResult<Grade> pageResult = new PageResult<>();
        pageResult.setTotal(pageInfo.getTotal());
        pageResult.setList(pageInfo.getList());
        pageResult.setPageNum(pageInfo.getPageNum());
        pageResult.setPageSize(pageInfo.getPageSize());

        return pageResult;
    }

    /**
     * 教师批改评分
     * <p>
     * 处理流程：
     * 1. 校验提交记录是否存在
     * 2. 查询该提交记录是否已有成绩
     * 3. 已有成绩则更新，没有则新增
     * 4. 更新提交记录状态为"已批改"（status=1）
     * </p>
     */
    @Override
    public void gradeSubmission(Long teacherId, GradeDTO dto) {
        // 校验提交记录是否存在
        Submission submission = submissionMapper.findById(dto.getSubmissionId());
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }

        // 查询是否已有成绩记录
        Grade existing = gradeMapper.findBySubmissionId(dto.getSubmissionId());

        if (existing != null) {
            // 已有成绩，更新评分和评语
            existing.setScore(dto.getScore());
            existing.setComment(dto.getComment());
            existing.setTeacherId(teacherId);
            existing.setGradeTime(new Date());
            gradeMapper.update(existing);
            log.info("更新评分成功: submissionId={}, score={}", dto.getSubmissionId(), dto.getScore());
        } else {
            // 没有成绩，新增成绩记录
            Grade grade = new Grade();
            grade.setSubmissionId(dto.getSubmissionId());
            grade.setScore(dto.getScore());
            grade.setComment(dto.getComment());
            grade.setTeacherId(teacherId);
            grade.setGradeTime(new Date());
            gradeMapper.insert(grade);
            log.info("新增评分成功: submissionId={}, score={}", dto.getSubmissionId(), dto.getScore());
        }

        // 更新提交记录状态为"已批改"
        submission.setStatus(Constants.SUBMISSION_GRADED);
        submissionMapper.update(submission);
    }

    /**
     * 获取作业成绩统计信息
     * <p>
     * 调用 Mapper 层的统计SQL，返回平均分、最高分、最低分和已批改人数。
     * </p>
     */
    @Override
    public Map<String, Object> getGradeStats(Long assignmentId) {
        return gradeMapper.getStatsByAssignmentId(assignmentId);
    }

    /**
     * 获取作业成绩分数段分布
     * <p>
     * 调用 Mapper 层的分布统计SQL，返回各分数段的人数。
     * </p>
     */
    @Override
    public List<Map<String, Object>> getScoreDistribution(Long assignmentId) {
        return gradeMapper.getScoreDistribution(assignmentId);
    }

    /**
     * 导出作业成绩为Excel文件
     * <p>
     * 使用 Apache POI 创建 .xlsx 格式的 Excel 文件，包含以下列：
     * 学生姓名、学号、作业标题、分数、评语、批改时间。
     * 设置响应头为文件下载模式，直接将文件流写入 HttpServletResponse。
     * </p>
     */
    @Override
    public void exportGrades(Long assignmentId, HttpServletResponse response) {
        // 查询该作业的所有成绩记录
        List<Grade> gradeList = gradeMapper.findByAssignmentId(assignmentId);

        try (Workbook workbook = new XSSFWorkbook()) {
            // 创建工作表
            Sheet sheet = workbook.createSheet("成绩列表");

            // 创建表头样式：加粗、居中
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // 创建表头行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"学生姓名", "学号", "作业标题", "分数", "评语", "批改时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据行
            for (int i = 0; i < gradeList.size(); i++) {
                Grade grade = gradeList.get(i);
                Row row = sheet.createRow(i + 1);

                row.createCell(0).setCellValue(grade.getStudentName() != null ? grade.getStudentName() : "");
                row.createCell(1).setCellValue(grade.getUsername() != null ? grade.getUsername() : "");
                row.createCell(2).setCellValue(grade.getAssignmentTitle() != null ? grade.getAssignmentTitle() : "");
                row.createCell(3).setCellValue(grade.getScore() != null ? grade.getScore().doubleValue() : 0);
                row.createCell(4).setCellValue(grade.getComment() != null ? grade.getComment() : "");
                row.createCell(5).setCellValue(grade.getGradeTime() != null ? DateUtil.formatDateTime(grade.getGradeTime()) : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 设置响应头，指定文件下载
            String fileName = URLEncoder.encode("成绩导出.xlsx", "UTF-8");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            response.setCharacterEncoding("UTF-8");

            // 将工作簿写入响应输出流
            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();

            log.info("导出成绩Excel成功: assignmentId={}, count={}", assignmentId, gradeList.size());
        } catch (IOException e) {
            log.error("导出成绩Excel失败: assignmentId={}, error={}", assignmentId, e.getMessage(), e);
            throw new RuntimeException("成绩导出失败：" + e.getMessage());
        }
    }
}
