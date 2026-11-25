package com.homework.controller;

import com.homework.common.Result;
import com.homework.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件管理控制器
 * <p>
 * 处理文件上传和下载请求。
 * 上传的文件按业务类型（type参数）分目录存储，
 * 下载时根据文件路径从服务器读取并以流的方式返回。
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileUtil fileUtil;

    /**
     * 文件上传
     * <p>
     * 接收前端上传的文件和业务类型参数，将文件保存到对应的子目录中。
     * 业务类型（type）决定文件存储的子目录，例如：
     * - homework：作业附件
     * - avatar：用户头像
     * - attachment：通用附件
     * </p>
     *
     * @param file 上传的文件
     * @param type 业务类型（子目录名称），默认为 "common"
     * @return 文件的相对存储路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file,
                                 @RequestParam(value = "type", required = false, defaultValue = "common") String type) {
        if (file.isEmpty()) {
            return Result.error("请选择要上传的文件");
        }

        String filePath = fileUtil.upload(file, type);
        return Result.success("文件上传成功", filePath);
    }

    /**
     * 文件下载
     * <p>
     * 根据请求路径中的文件相对路径，从服务器读取文件并以流的方式返回给客户端。
     * 设置 Content-Disposition 头实现浏览器下载提示。
     * </p>
     * <p>
     * 访问路径示例：/api/file/download/homework/20260328/a1b2c3d4_作业.pdf
     * </p>
     *
     * @param request  HTTP请求对象（用于解析文件路径）
     * @param response HTTP响应对象（用于写入文件流）
     */
    @GetMapping("/download/**")
    public void download(HttpServletRequest request, HttpServletResponse response) {
        // 从请求URI中提取文件相对路径（去掉 /api/file/download/ 前缀）
        // 注意：request.getRequestURI() 返回的是 URL 编码后的路径，
        // 若文件名含中文等非 ASCII 字符，必须先解码才能定位到物理文件
        String rawPath = request.getRequestURI().replace("/api/file/download/", "");
        String filePath = decodePath(rawPath);

        // 获取文件绝对路径
        String absolutePath = fileUtil.getAbsolutePath(filePath);
        if (absolutePath == null) {
            writeErrorResponse(response, "文件路径无效");
            return;
        }

        File file = new File(absolutePath);
        if (!file.exists()) {
            writeErrorResponse(response, "文件不存在");
            return;
        }

        // 从文件路径中提取原始文件名（去掉UUID前缀）
        String fileName = file.getName();
        int underscoreIndex = fileName.indexOf("_");
        if (underscoreIndex > 0) {
            fileName = fileName.substring(underscoreIndex + 1);
        }

        try {
            // 设置响应头：文件下载
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));
            response.setContentLengthLong(file.length());

            // 使用缓冲流读取文件并写入响应输出流
            try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
                 BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream())) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    bos.write(buffer, 0, bytesRead);
                }
                bos.flush();
            }

            log.info("文件下载成功: {}", filePath);
        } catch (IOException e) {
            log.error("文件下载失败: {}", e.getMessage(), e);
            writeErrorResponse(response, "文件下载失败");
        }
    }

    /**
     * 文件在线预览
     * <p>
     * 与下载接口的区别：
     * - 设置 Content-Disposition 为 inline，让浏览器直接渲染（图片、PDF、文本等）
     * - 根据文件扩展名设置正确的 Content-Type
     * - 允许通过 URL 中的 token 参数传递鉴权信息（兼容 img/iframe 等无法设置 Header 的场景）
     * </p>
     * <p>
     * 访问路径示例：/api/file/preview/homework/20260328/a1b2c3d4_作业.pdf
     * </p>
     *
     * @param request  HTTP请求对象
     * @param response HTTP响应对象
     */
    @GetMapping("/preview/**")
    public void preview(HttpServletRequest request, HttpServletResponse response) {
        // 从请求URI中提取文件相对路径（需 URL 解码以支持中文文件名）
        String rawPath = request.getRequestURI().replace("/api/file/preview/", "");
        String filePath = decodePath(rawPath);

        // 获取文件绝对路径
        String absolutePath = fileUtil.getAbsolutePath(filePath);
        if (absolutePath == null) {
            writeErrorResponse(response, "文件路径无效");
            return;
        }

        File file = new File(absolutePath);
        if (!file.exists()) {
            writeErrorResponse(response, "文件不存在");
            return;
        }

        // 提取原始文件名
        String fileName = file.getName();
        int underscoreIndex = fileName.indexOf("_");
        if (underscoreIndex > 0) {
            fileName = fileName.substring(underscoreIndex + 1);
        }

        try {
            // 根据扩展名设置 Content-Type
            String contentType = resolveContentType(fileName);
            response.setContentType(contentType);
            // inline 让浏览器直接展示，而不是触发下载
            response.setHeader("Content-Disposition",
                    "inline;filename=" + URLEncoder.encode(fileName, "UTF-8"));
            response.setContentLengthLong(file.length());

            try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
                 BufferedOutputStream bos = new BufferedOutputStream(response.getOutputStream())) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = bis.read(buffer)) != -1) {
                    bos.write(buffer, 0, bytesRead);
                }
                bos.flush();
            }

            log.info("文件预览成功: {}", filePath);
        } catch (IOException e) {
            log.error("文件预览失败: {}", e.getMessage(), e);
            writeErrorResponse(response, "文件预览失败");
        }
    }

    /**
     * 对请求 URI 中的文件路径进行 URL 解码。
     * <p>
     * 浏览器在发起请求时会对中文等非 ASCII 字符进行百分号编码（如 %E4%xx），
     * 而 request.getRequestURI() 返回的正是这些未解码的原始路径。
     * 直接拿这个路径去查找本地文件会发生“文件不存在”。
     * </p>
     */
    private String decodePath(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) {
            return rawPath;
        }
        try {
            // URLDecoder 会把 + 解成空格，这里先转义以避免破坏原始文件名
            return URLDecoder.decode(rawPath.replace("+", "%2B"), StandardCharsets.UTF_8.name());
        } catch (Exception e) {
            log.warn("URL 解码失败，使用原始路径: {}", rawPath, e);
            return rawPath;
        }
    }

    /**
     * 根据文件扩展名解析 Content-Type
     */
    private String resolveContentType(String fileName) {
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) return "application/pdf";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".gif")) return "image/gif";
        if (lower.endsWith(".bmp")) return "image/bmp";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".txt") || lower.endsWith(".md") || lower.endsWith(".log")) return "text/plain;charset=UTF-8";
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html;charset=UTF-8";
        if (lower.endsWith(".json")) return "application/json;charset=UTF-8";
        if (lower.endsWith(".xml")) return "application/xml;charset=UTF-8";
        if (lower.endsWith(".css")) return "text/css;charset=UTF-8";
        if (lower.endsWith(".js")) return "application/javascript;charset=UTF-8";
        // 代码类文件，按文本预览
        if (lower.endsWith(".java") || lower.endsWith(".py") || lower.endsWith(".c") || lower.endsWith(".cpp")
                || lower.endsWith(".h") || lower.endsWith(".hpp") || lower.endsWith(".cs") || lower.endsWith(".go")
                || lower.endsWith(".rs") || lower.endsWith(".php") || lower.endsWith(".rb") || lower.endsWith(".ts")
                || lower.endsWith(".vue") || lower.endsWith(".sql") || lower.endsWith(".sh") || lower.endsWith(".yml")
                || lower.endsWith(".yaml") || lower.endsWith(".properties") || lower.endsWith(".kt")
                || lower.endsWith(".swift") || lower.endsWith(".scala")) {
            return "text/plain;charset=UTF-8";
        }
        if (lower.endsWith(".mp4")) return "video/mp4";
        if (lower.endsWith(".mp3")) return "audio/mpeg";
        return "application/octet-stream";
    }

    /**
     * 向响应中写入错误信息
     * <p>
     * 当文件下载出错时，以 JSON 格式返回错误提示。
     * </p>
     *
     * @param response HTTP响应对象
     * @param message  错误信息
     */
    private void writeErrorResponse(HttpServletResponse response, String message) {
        try {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            response.getWriter().write("{\"code\":404,\"message\":\"" + message + "\",\"data\":null}");
        } catch (IOException e) {
            log.error("写入错误响应失败: {}", e.getMessage());
        }
    }
}
