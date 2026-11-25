package com.homework.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.homework.config.DashScopeConfig;
import com.homework.service.DashScopeService;
import com.homework.util.TextPreprocessor;
import com.homework.util.VectorUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 阿里云 DashScope（通义千问）AI 大模型服务实现类
 * <p>
 * 通过 OkHttp 客户端调用 DashScope 的 OpenAI 兼容接口，实现文本对话、视觉分析、
 * 相似度计算等 AI 能力。所有 API 调用均包含完善的异常处理和日志记录。
 * </p>
 * <p>
 * 核心依赖：
 * - OkHttp3：HTTP 客户端，用于发送 POST 请求到 DashScope API
 * - FastJSON2：JSON 序列化/反序列化，用于构建请求体和解析响应
 * - DashScopeConfig：配置类，提供 API 密钥、模型名称、接口地址等配置
 * </p>
 *
 * @author homework
 */
@Slf4j
@Service
public class DashScopeServiceImpl implements DashScopeService {

    @Autowired
    private DashScopeConfig dashScopeConfig;

    /** OkHttp JSON 媒体类型常量 */
    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    /**
     * 创建带超时配置的 OkHttp 客户端
     * <p>
     * 根据 DashScopeConfig 中配置的超时时间创建客户端实例，
     * 连接超时、读取超时、写入超时均使用相同的配置值。
     * </p>
     *
     * @return 配置好超时参数的 OkHttpClient 实例
     */
    private OkHttpClient buildClient() {
        int timeout = dashScopeConfig.getHttpTimeout() != null ? dashScopeConfig.getHttpTimeout() : 60;
        return new OkHttpClient.Builder()
                .connectTimeout(timeout, TimeUnit.SECONDS)
                .readTimeout(timeout, TimeUnit.SECONDS)
                .writeTimeout(timeout, TimeUnit.SECONDS)
                .build();
    }

    /**
     * 文本对话补全
     * <p>
     * 构建符合 OpenAI 兼容格式的请求体，发送到 DashScope 的对话补全接口，
     * 解析响应 JSON 获取模型回复内容。
     * </p>
     * <p>
     * 请求体格式：
     * {
     *   "model": "qwen-turbo",
     *   "messages": [
     *     {"role": "system", "content": "系统提示词"},
     *     {"role": "user", "content": "用户消息"}
     *   ]
     * }
     * </p>
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户消息
     * @return AI 模型的回复文本，调用失败时返回空字符串
     */
    @Override
    public String chatCompletion(String systemPrompt, String userMessage) {
        try {
            // 构建消息数组
            JSONArray messages = new JSONArray();

            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", dashScopeConfig.getTextModel());
            requestBody.put("messages", messages);

            // 发送 HTTP 请求并解析响应
            String responseStr = sendRequest(requestBody.toJSONString());
            return parseResponseContent(responseStr);
        } catch (Exception e) {
            log.error("文本对话补全调用失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 视觉对话补全
     * <p>
     * 构建包含图片的多模态请求体，发送到 DashScope 的视觉模型接口。
     * 用户消息部分使用数组格式，包含文本和图片两种内容类型。
     * </p>
     * <p>
     * 请求体格式：
     * {
     *   "model": "qwen-vl-plus",
     *   "messages": [
     *     {"role": "system", "content": "系统提示词"},
     *     {"role": "user", "content": [
     *       {"type": "text", "text": "用户消息"},
     *       {"type": "image_url", "image_url": {"url": "data:image/jpeg;base64,..."}}
     *     ]}
     *   ]
     * }
     * </p>
     *
     * @param systemPrompt 系统提示词
     * @param userMessage  用户文本消息
     * @param imageBase64  图片的 Base64 编码字符串
     * @return AI 模型对图片的分析结果文本，调用失败时返回空字符串
     */
    @Override
    public String visionCompletion(String systemPrompt, String userMessage, String imageBase64) {
        try {
            // 构建消息数组
            JSONArray messages = new JSONArray();

            // 系统消息
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            // 用户消息（多模态格式：文本 + 图片）
            JSONArray userContent = new JSONArray();

            // 文本部分
            JSONObject textPart = new JSONObject();
            textPart.put("type", "text");
            textPart.put("text", userMessage);
            userContent.add(textPart);

            // 图片部分（Base64 编码）
            JSONObject imagePart = new JSONObject();
            imagePart.put("type", "image_url");
            JSONObject imageUrl = new JSONObject();
            imageUrl.put("url", "data:image/jpeg;base64," + imageBase64);
            imagePart.put("image_url", imageUrl);
            userContent.add(imagePart);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userContent);
            messages.add(userMsg);

            // 构建请求体
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", dashScopeConfig.getVisionModel());
            requestBody.put("messages", messages);

            // 发送 HTTP 请求并解析响应
            String responseStr = sendRequest(requestBody.toJSONString());
            return parseResponseContent(responseStr);
        } catch (Exception e) {
            log.error("视觉对话补全调用失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 提取文本的语义特征向量（Text Embedding）
     * <p>
     * 调用 DashScope 文本向量模型，将文本映射为高维语义特征向量。
     * 请求体格式：{"model": "text-embedding-v2", "input": "待向量化文本"}
     * 响应体从 data[0].embedding 中解析出向量数组。
     * </p>
     *
     * @param text 待提取向量的文本
     * @return 语义特征向量；调用失败或文本为空时返回长度为 0 的数组
     */
    @Override
    public double[] getTextEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new double[0];
        }
        try {
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", dashScopeConfig.getEmbeddingModel());
            requestBody.put("input", text);

            String responseStr = sendRequest(dashScopeConfig.getEmbeddingUrl(), requestBody.toJSONString());
            return parseEmbedding(responseStr);
        } catch (Exception e) {
            log.error("提取文本语义特征向量失败: {}", e.getMessage(), e);
            return new double[0];
        }
    }

    /**
     * 计算两段文本的相似度
     * <p>
     * 文档抄袭检测（D-02）流程：文本预处理（分词、去停用词）→ 调用 Text Embedding
     * 模型提取两段文本的语义特征向量 → 余弦相似度计算 → 输出 0-100 的相似度百分比。
     * </p>
     *
     * @param text1 第一段文本
     * @param text2 第二段文本
     * @return 相似度百分比（0.0-100.0）
     */
    @Override
    public double calculateTextSimilarity(String text1, String text2) {
        try {
            // 1. 文本预处理：分词、去停用词
            String processed1 = TextPreprocessor.preprocess(text1);
            String processed2 = TextPreprocessor.preprocess(text2);
            if (processed1.isEmpty() || processed2.isEmpty()) {
                log.warn("文本预处理后为空，无法计算相似度");
                return 0.0;
            }

            // 2. 提取语义特征向量
            double[] vector1 = getTextEmbedding(processed1);
            double[] vector2 = getTextEmbedding(processed2);
            if (vector1.length == 0 || vector2.length == 0) {
                log.warn("语义特征向量提取失败，无法计算文本相似度");
                return 0.0;
            }

            // 3. 余弦相似度计算
            return VectorUtil.cosineSimilarityPercent(vector1, vector2);
        } catch (Exception e) {
            log.error("计算文本相似度失败: {}", e.getMessage(), e);
            return 0.0;
        }
    }

    /**
     * 计算两段代码的相似度
     * <p>
     * 通过 AI 文本模型分析两段代码的相似程度，综合考虑代码结构、逻辑流程、
     * 变量命名模式等因素。系统提示词要求模型只返回一个 0-100 的数字。
     * </p>
     *
     * @param code1 第一段代码
     * @param code2 第二段代码
     * @return 相似度百分比（0.0-100.0）
     */
    @Override
    public double calculateCodeSimilarity(String code1, String code2) {
        try {
            String systemPrompt = "你是一个代码相似度分析专家。请分析以下两段代码的相似度，考虑代码结构、逻辑流程、变量命名模式等因素。只返回一个0到100之间的数字，表示相似度百分比，不要返回任何其他内容。";
            String userMessage = "代码1：\n" + code1 + "\n\n代码2：\n" + code2;

            String result = chatCompletion(systemPrompt, userMessage);
            return parseSimilarityResult(result);
        } catch (Exception e) {
            log.error("计算代码相似度失败: {}", e.getMessage(), e);
            return 0.0;
        }
    }

    /**
     * 计算两张图片的相似度
     * <p>
     * 图片抄袭检测（D-04）流程：
     * 1. 分别读取两张图片文件并转换为 Base64 编码
     * 2. 调用通义千问 VL 多模态大模型对图片进行内容理解，生成详细描述
     * 3. 调用 Text Embedding 模型将两段描述生成语义特征向量
     * 4. 对两个语义特征向量进行余弦相似度计算
     * </p>
     * <p>
     * 通过「VL 内容理解 → 语义特征向量生成 → 向量相似度计算」的链路，可识别复制、
     * 裁剪、缩放、内容改写等多种图片抄袭行为。
     * </p>
     *
     * @param imagePath1 第一张图片的绝对路径
     * @param imagePath2 第二张图片的绝对路径
     * @return 相似度百分比（0.0-100.0）
     */
    @Override
    public double calculateImageSimilarity(String imagePath1, String imagePath2) {
        try {
            // 1. 读取图片文件并转换为 Base64 编码
            String base64Image1 = imageToBase64(imagePath1);
            String base64Image2 = imageToBase64(imagePath2);

            if (base64Image1 == null || base64Image2 == null) {
                log.warn("图片文件读取失败，无法计算相似度: path1={}, path2={}", imagePath1, imagePath2);
                return 0.0;
            }

            // 2. 调用视觉模型进行图片内容理解，生成详细描述
            String systemPrompt = "你是一个图片内容理解专家。请详细描述图片内容。";
            String descriptionPrompt = "请详细描述这张图片的内容、主体对象、布局结构、颜色搭配、文字信息等所有可识别的细节。";

            String description1 = visionCompletion(systemPrompt, descriptionPrompt, base64Image1);
            String description2 = visionCompletion(systemPrompt, descriptionPrompt, base64Image2);
            log.info("图片内容理解完成: desc1Length={}, desc2Length={}", description1.length(), description2.length());

            if (description1.isEmpty() || description2.isEmpty()) {
                log.warn("图片内容理解失败，无法生成语义特征向量");
                return 0.0;
            }

            // 3. 将图片描述生成语义特征向量
            double[] vector1 = getTextEmbedding(description1);
            double[] vector2 = getTextEmbedding(description2);
            if (vector1.length == 0 || vector2.length == 0) {
                log.warn("图片语义特征向量生成失败，无法计算相似度");
                return 0.0;
            }

            // 4. 向量余弦相似度计算
            return VectorUtil.cosineSimilarityPercent(vector1, vector2);
        } catch (Exception e) {
            log.error("计算图片相似度失败: {}", e.getMessage(), e);
            return 0.0;
        }
    }

    /**
     * 发送 HTTP POST 请求到 DashScope 对话补全接口（使用配置中的 chatUrl）。
     *
     * @param jsonBody JSON 格式的请求体字符串
     * @return API 响应的原始 JSON 字符串
     * @throws IOException 网络请求失败时抛出异常
     */
    private String sendRequest(String jsonBody) throws IOException {
        return sendRequest(dashScopeConfig.getChatUrl(), jsonBody);
    }

    /**
     * 发送 HTTP POST 请求到指定的 DashScope API 接口。
     * <p>
     * 使用 OkHttp 客户端发送 JSON 格式的 POST 请求，
     * 请求头包含 Authorization（Bearer Token）和 Content-Type。
     * </p>
     *
     * @param url      目标接口地址（对话补全或 Embedding 接口）
     * @param jsonBody JSON 格式的请求体字符串
     * @return API 响应的原始 JSON 字符串
     * @throws IOException 网络请求失败时抛出异常
     */
    private String sendRequest(String url, String jsonBody) throws IOException {
        OkHttpClient client = buildClient();

        RequestBody body = RequestBody.create(jsonBody, JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + dashScopeConfig.getApiKey())
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        log.debug("发送 DashScope API 请求: url={}", url);

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "无响应体";
                log.error("DashScope API 请求失败: code={}, body={}", response.code(), errorBody);
                throw new IOException("DashScope API 请求失败，状态码: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            log.debug("DashScope API 响应: {}", responseBody.length() > 200 ? responseBody.substring(0, 200) + "..." : responseBody);
            return responseBody;
        }
    }

    /**
     * 解析 DashScope API 响应中的内容字段
     * <p>
     * 从响应 JSON 中提取 choices[0].message.content 字段的值，
     * 即 AI 模型生成的回复文本。
     * </p>
     * <p>
     * 响应格式示例：
     * {
     *   "choices": [{
     *     "message": {
     *       "role": "assistant",
     *       "content": "模型回复内容"
     *     }
     *   }]
     * }
     * </p>
     *
     * @param responseStr API 响应的原始 JSON 字符串
     * @return 模型回复的文本内容，解析失败时返回空字符串
     */
    private String parseResponseContent(String responseStr) {
        try {
            JSONObject responseJson = JSON.parseObject(responseStr);
            JSONArray choices = responseJson.getJSONArray("choices");
            if (choices != null && !choices.isEmpty()) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject message = firstChoice.getJSONObject("message");
                if (message != null) {
                    String content = message.getString("content");
                    return content != null ? content.trim() : "";
                }
            }
            log.warn("DashScope API 响应格式异常，无法解析 content: {}", responseStr);
            return "";
        } catch (Exception e) {
            log.error("解析 DashScope API 响应失败: {}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 解析 DashScope Embedding 接口响应中的向量数据
     * <p>
     * 从响应 JSON 中提取 data[0].embedding 字段的浮点数组。
     * 响应格式示例：
     * {
     *   "data": [{"embedding": [0.1, 0.2, ...], "index": 0}],
     *   "model": "text-embedding-v2"
     * }
     * </p>
     *
     * @param responseStr API 响应的原始 JSON 字符串
     * @return 语义特征向量；解析失败时返回长度为 0 的数组
     */
    private double[] parseEmbedding(String responseStr) {
        try {
            JSONObject responseJson = JSON.parseObject(responseStr);
            JSONArray data = responseJson.getJSONArray("data");
            if (data != null && !data.isEmpty()) {
                JSONObject first = data.getJSONObject(0);
                JSONArray embedding = first.getJSONArray("embedding");
                if (embedding != null && !embedding.isEmpty()) {
                    double[] vector = new double[embedding.size()];
                    for (int i = 0; i < embedding.size(); i++) {
                        vector[i] = embedding.getDoubleValue(i);
                    }
                    return vector;
                }
            }
            log.warn("DashScope Embedding 响应格式异常，无法解析向量: {}", responseStr);
            return new double[0];
        } catch (Exception e) {
            log.error("解析 DashScope Embedding 响应失败: {}", e.getMessage(), e);
            return new double[0];
        }
    }

    /**
     * 解析相似度计算结果
     * <p>
     * 将 AI 模型返回的相似度数字字符串解析为 double 值。
     * 模型可能返回带有空格或其他非数字字符的内容，需要先清理再解析。
     * 解析结果限制在 0.0-100.0 范围内。
     * </p>
     *
     * @param result AI 模型返回的相似度字符串
     * @return 相似度百分比（0.0-100.0），解析失败时返回 0.0
     */
    private double parseSimilarityResult(String result) {
        if (result == null || result.isEmpty()) {
            return 0.0;
        }
        try {
            // 清理字符串，只保留数字和小数点
            String cleaned = result.replaceAll("[^0-9.]", "");
            if (cleaned.isEmpty()) {
                log.warn("相似度结果解析失败，无有效数字: {}", result);
                return 0.0;
            }
            double similarity = Double.parseDouble(cleaned);
            // 确保结果在 0-100 范围内
            similarity = Math.max(0.0, Math.min(100.0, similarity));
            log.debug("相似度解析结果: 原始={}, 解析={}", result, similarity);
            return similarity;
        } catch (NumberFormatException e) {
            log.warn("相似度结果解析失败: {}", result);
            return 0.0;
        }
    }

    /**
     * 将图片文件转换为 Base64 编码字符串
     * <p>
     * 读取指定路径的图片文件的全部字节内容，使用 Java 标准库的 Base64 编码器
     * 将其转换为字符串格式，用于通过 API 传输图片数据。
     * </p>
     *
     * @param imagePath 图片文件的绝对路径
     * @return Base64 编码字符串，文件不存在或读取失败时返回 null
     */
    private String imageToBase64(String imagePath) {
        try {
            File file = new File(imagePath);
            if (!file.exists()) {
                log.warn("图片文件不存在: {}", imagePath);
                return null;
            }
            byte[] fileBytes = Files.readAllBytes(file.toPath());
            return Base64.getEncoder().encodeToString(fileBytes);
        } catch (IOException e) {
            log.error("读取图片文件失败: path={}, error={}", imagePath, e.getMessage(), e);
            return null;
        }
    }
}
