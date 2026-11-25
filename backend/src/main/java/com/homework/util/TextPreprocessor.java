package com.homework.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 文本预处理工具类
 * <p>
 * 实现文档抄袭检测（D-02）流程中的「文本预处理」环节：分词、去停用词。
 * 处理后的纯净词序列再交由 Embedding 模型提取语义特征向量。
 * </p>
 * <p>
 * 处理流程：
 * 1. 统一转小写、去除多余空白与标点等噪声字符
 * 2. 分词：英文/数字按词切分，中文按单字切分（轻量级分词）
 * 3. 去停用词：剔除中英文常见停用词，保留有效语义词
 * </p>
 *
 * @author homework
 */
public final class TextPreprocessor {

    private TextPreprocessor() {
    }

    /**
     * 分词正则：英文单词、数字串、单个中文字符
     */
    private static final Pattern TOKEN_PATTERN =
            Pattern.compile("[a-zA-Z]+|[0-9]+|[\\u4e00-\\u9fa5]");

    /**
     * 停用词集合（中英文常见停用词，去除后不影响语义判断）
     */
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            // 英文停用词
            "a", "an", "the", "and", "or", "but", "if", "of", "at", "by", "for",
            "with", "to", "from", "in", "on", "is", "are", "was", "were", "be",
            "been", "being", "this", "that", "these", "those", "it", "its", "as",
            "do", "does", "did", "has", "have", "had", "not", "no", "so", "than",
            // 中文停用词
            "的", "了", "和", "是", "在", "我", "有", "他", "这", "那", "也", "就",
            "都", "而", "及", "与", "或", "一个", "我们", "你们", "他们", "它", "其",
            "之", "为", "以", "于", "对", "等", "中", "上", "下", "把", "被", "让",
            "着", "过", "吗", "呢", "吧", "啊", "呀", "哦", "嗯"
    ));

    /**
     * 对文本进行预处理（分词 + 去停用词），返回处理后的词序列。
     *
     * @param text 原始文本
     * @return 分词去停用词后的词列表，文本为空时返回空列表
     */
    public static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return tokens;
        }

        Matcher matcher = TOKEN_PATTERN.matcher(text.toLowerCase());
        while (matcher.find()) {
            String token = matcher.group();
            if (!STOP_WORDS.contains(token)) {
                tokens.add(token);
            }
        }
        return tokens;
    }

    /**
     * 对文本进行预处理并以空格拼接为纯净文本，便于送入 Embedding 模型。
     *
     * @param text 原始文本
     * @return 预处理后的纯净文本，文本为空时返回空字符串
     */
    public static String preprocess(String text) {
        List<String> tokens = tokenize(text);
        if (tokens.isEmpty()) {
            return "";
        }
        return String.join(" ", tokens);
    }
}
