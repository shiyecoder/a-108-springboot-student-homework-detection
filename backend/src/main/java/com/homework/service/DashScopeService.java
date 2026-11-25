package com.homework.service;

/**
 * 阿里云 DashScope（通义千问）AI 大模型服务接口
 * <p>
 * 封装与 DashScope API 的交互逻辑，提供以下核心能力：
 * - 文本对话补全（chatCompletion）：调用文本模型进行对话式推理
 * - 视觉对话补全（visionCompletion）：调用视觉模型，支持图片输入的多模态推理
 * - 文本向量提取（getTextEmbedding）：调用 Embedding 模型提取文本语义特征向量
 * - 文本相似度计算（calculateTextSimilarity）：预处理 + Embedding 语义向量 + 余弦相似度
 * - 代码相似度计算（calculateCodeSimilarity）：利用大模型对代码进行语义辅助分析
 * - 图片相似度计算（calculateImageSimilarity）：VL 内容理解 + 语义向量 + 向量相似度
 * </p>
 * <p>
 * 该接口是抄袭检测模块的核心依赖，DetectionService 通过调用本接口的方法
 * 对学生提交的作业文件进行两两比对，从而判断是否存在抄袭行为。
 * </p>
 *
 * @author homework
 */
public interface DashScopeService {

    /**
     * 文本对话补全
     * <p>
     * 调用 DashScope 文本模型（如 qwen-turbo），发送系统提示词和用户消息，
     * 获取模型的回复内容。用于文本分析、相似度判断等场景。
     * </p>
     *
     * @param systemPrompt 系统提示词（设定 AI 的角色和行为规范）
     * @param userMessage  用户消息（需要 AI 处理的具体内容）
     * @return AI 模型的回复文本内容
     */
    String chatCompletion(String systemPrompt, String userMessage);

    /**
     * 视觉对话补全
     * <p>
     * 调用 DashScope 视觉模型（如 qwen-vl-plus），支持同时输入文本和图片，
     * 获取模型对图片内容的分析结果。用于图片识别、手写作业 OCR 等场景。
     * </p>
     *
     * @param systemPrompt 系统提示词（设定 AI 的角色和行为规范）
     * @param userMessage  用户文本消息（对图片的分析要求）
     * @param imageBase64  图片的 Base64 编码字符串
     * @return AI 模型对图片的分析结果文本
     */
    String visionCompletion(String systemPrompt, String userMessage, String imageBase64);

    /**
     * 提取文本的语义特征向量（Text Embedding）
     * <p>
     * 调用 DashScope 文本向量模型（如 text-embedding-v2），将一段文本映射为
     * 高维语义特征向量，供后续余弦相似度计算使用。是文档抄袭检测（D-02）与
     * 图片抄袭检测（D-04）中「语义特征向量提取/生成」环节的底层能力。
     * </p>
     *
     * @param text 待提取向量的文本
     * @return 语义特征向量；调用失败或文本为空时返回长度为 0 的数组
     */
    double[] getTextEmbedding(String text);

    /**
     * 计算两段文本的相似度
     * <p>
     * 文档抄袭检测（D-02）流程实现：文本预处理（分词、去停用词）→ 调用 Text Embedding
     * 模型提取两段文本的语义特征向量 → 余弦相似度计算 → 输出 0-100 的相似度百分比。
     * 主要用于文档类作业（.doc、.docx、.txt、.pdf）的抄袭检测。
     * </p>
     *
     * @param text1 第一段文本内容
     * @param text2 第二段文本内容
     * @return 相似度百分比（0.0-100.0），解析失败时返回 0.0
     */
    double calculateTextSimilarity(String text1, String text2);

    /**
     * 计算两段代码的相似度
     * <p>
     * 利用 AI 文本模型分析两段代码的相似程度，综合考虑代码结构、逻辑流程、
     * 变量命名模式等因素，返回 0-100 之间的相似度百分比。
     * 主要用于代码类作业（.java、.py、.c、.cpp、.js 等）的抄袭检测。
     * </p>
     *
     * @param code1 第一段代码内容
     * @param code2 第二段代码内容
     * @return 相似度百分比（0.0-100.0），解析失败时返回 0.0
     */
    double calculateCodeSimilarity(String code1, String code2);

    /**
     * 计算两张图片的相似度
     * <p>
     * 图片抄袭检测（D-04）流程实现：调用通义千问 VL 多模态大模型对两张图片进行
     * 内容理解（生成详细描述）→ 调用 Text Embedding 模型将描述生成语义特征向量 →
     * 向量余弦相似度计算 → 输出相似度百分比，可识别复制、裁剪、缩放、内容改写等抄袭行为。
     * 主要用于图片类作业（.jpg、.png、.gif、.bmp）的抄袭检测。
     * </p>
     *
     * @param imagePath1 第一张图片的绝对路径
     * @param imagePath2 第二张图片的绝对路径
     * @return 相似度百分比（0.0-100.0），出错时返回 0.0
     */
    double calculateImageSimilarity(String imagePath1, String imagePath2);
}
