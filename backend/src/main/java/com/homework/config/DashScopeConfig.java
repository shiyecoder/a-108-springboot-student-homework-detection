package com.homework.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 DashScope（通义千问）AI 大模型配置类
 * <p>
 * 使用 @ConfigurationProperties 注解自动绑定 application.yml 中
 * 以 "ai.dashscope" 为前缀的配置项到对应的字段上。
 * 系统通过调用 DashScope API 实现以下 AI 功能：
 * - 文本相似度分析（用于抄袭检测）
 * - 作业内容智能分析
 * - 图片识别（支持手写作业的 OCR 识别）
 * </p>
 * <p>
 * 配置项说明：
 * - apiKey: DashScope API 的访问密钥
 * - chatUrl: 对话补全接口的完整 URL
 * - textModel: 文本处理使用的模型（如 qwen-turbo）
 * - visionModel: 视觉处理使用的模型（如 qwen-vl-plus，支持图片输入）
 * - httpTimeout: HTTP 请求的超时时间（秒），防止长时间等待
 * </p>
 *
 * @author homework
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai.dashscope")
public class DashScopeConfig {

    /** DashScope API 访问密钥 */
    private String apiKey;

    /** 对话补全接口地址 */
    private String chatUrl;

    /** 文本向量（Embedding）接口地址（用于提取语义特征向量） */
    private String embeddingUrl;

    /** 文本模型名称（用于文本分析、相似度检测等） */
    private String textModel;

    /** 视觉模型名称（用于图片识别、手写作业 OCR 等） */
    private String visionModel;

    /** 文本向量模型名称（用于文档/图片语义特征向量提取） */
    private String embeddingModel;

    /** HTTP 请求超时时间（单位：秒） */
    private Integer httpTimeout;
}
