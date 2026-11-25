package com.homework.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件操作工具类
 * <p>
 * 提供文件上传、删除和路径处理等功能。
 * 文件存储采用分目录管理策略，按照 {子目录}/{日期}/{UUID_原始文件名} 的结构存储，
 * 避免文件名冲突，同时便于按日期和业务类型管理文件。
 * </p>
 * <p>
 * 存储路径示例：
 * - 作业附件：D:/学生作业管理和抄袭检测系统/homework/20260328/a1b2c3d4_数学作业.pdf
 * - 用户头像：D:/学生作业管理和抄袭检测系统/avatar/20260328/e5f6g7h8_头像.jpg
 * </p>
 *
 * @author homework
 */
@Slf4j
@Component
public class FileUtil {

    /** 文件上传根路径（从配置文件注入） */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 上传文件
     * <p>
     * 将前端上传的文件保存到本地磁盘。存储路径格式为：
     * {uploadPath}/{subDir}/{yyyyMMdd}/{UUID前8位}_{原始文件名}
     * </p>
     * <p>
     * 处理流程：
     * 1. 生成日期目录（按天分目录，避免单个目录文件过多）
     * 2. 生成唯一文件名（UUID 前缀 + 原始文件名，防止重名覆盖）
     * 3. 创建目录结构（如果不存在）
     * 4. 将文件内容写入磁盘
     * 5. 返回相对路径（用于存储到数据库，前端通过 /upload/ 前缀访问）
     * </p>
     *
     * @param file   前端上传的文件对象
     * @param subDir 子目录名称（如 "homework"、"avatar" 等，用于区分不同业务的文件）
     * @return 文件的相对存储路径（如 "homework/20260328/a1b2c3d4_作业.pdf"）
     * @throws RuntimeException 文件保存失败时抛出异常
     */
    public String upload(MultipartFile file, String subDir) {
        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();

        // 生成日期目录名（格式：yyyyMMdd）
        String datePath = new SimpleDateFormat("yyyyMMdd").format(new Date());

        // 生成唯一文件名：UUID 前 8 位 + 下划线 + 原始文件名
        String uniqueFileName = UUID.randomUUID().toString().substring(0, 8) + "_" + originalFilename;

        // 拼接完整的存储目录路径
        String dirPath = uploadPath + subDir + File.separator + datePath;
        File dir = new File(dirPath);

        // 如果目录不存在则创建（包括所有父目录）
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                log.error("创建文件目录失败: {}", dirPath);
                throw new RuntimeException("文件上传失败：无法创建存储目录");
            }
        }

        // 拼接完整的文件存储路径
        File destFile = new File(dir, uniqueFileName);

        try {
            // 将上传的文件内容写入目标文件
            file.transferTo(destFile);
            log.info("文件上传成功: {}", destFile.getAbsolutePath());
        } catch (IOException e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传失败：" + e.getMessage());
        }

        // 返回相对路径（用于存储到数据库和前端访问）
        return subDir + "/" + datePath + "/" + uniqueFileName;
    }

    /**
     * 删除文件
     * <p>
     * 根据相对路径删除本地磁盘上的文件。
     * 通常在删除作业提交记录或用户头像时调用。
     * </p>
     *
     * @param filePath 文件的相对路径（如 "homework/20260328/a1b2c3d4_作业.pdf"）
     * @return true-删除成功；false-删除失败或文件不存在
     */
    public boolean delete(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }

        File file = new File(uploadPath + filePath);
        if (file.exists()) {
            boolean deleted = file.delete();
            if (deleted) {
                log.info("文件删除成功: {}", file.getAbsolutePath());
            } else {
                log.warn("文件删除失败: {}", file.getAbsolutePath());
            }
            return deleted;
        }

        log.warn("文件不存在，无法删除: {}", file.getAbsolutePath());
        return false;
    }

    /**
     * 获取文件的绝对路径
     * <p>
     * 将数据库中存储的相对路径转换为本地磁盘的绝对路径。
     * 用于文件下载、抄袭检测读取文件内容等场景。
     * </p>
     *
     * @param relativePath 文件的相对路径
     * @return 文件的绝对路径（如 "D:/学生作业管理和抄袭检测系统/homework/20260328/a1b2c3d4_作业.pdf"）
     */
    public String getAbsolutePath(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return null;
        }
        return uploadPath + relativePath;
    }
}
