package com.homework.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 代码结构分析工具类
 * <p>
 * 实现代码抄袭检测（D-03）流程中的「结构特征提取与相似度匹配」环节：
 * 将源代码转换为反映语法结构的归一化 Token 序列（近似 AST 抽象语法树的结构特征），
 * 并提取函数调用关系特征，在过滤注释、变量名替换等干扰后进行相似度匹配。
 * </p>
 * <p>
 * 处理流程：
 * 1. 去除注释（行注释 //、# 与块注释），过滤注释干扰
 * 2. 词法分析：将代码切分为 Token；标识符统一归一化为 ID、字符串归一化为 STR、
 *    数字归一化为 NUM，从而过滤「变量名替换」一类的表层伪装
 * 3. 保留语言关键字、运算符与结构符号，得到反映语法结构的 Token 序列
 * 4. 提取函数调用关系特征（被调用的方法/函数名集合）
 * 5. 结构相似度：对归一化 Token 序列做 k-gram 指纹的 Jaccard 匹配
 *    调用相似度：对函数调用名集合做 Jaccard 匹配
 *    两者加权得到最终的结构相似度
 * </p>
 * <p>
 * 该结构相似度用于刻画代码的「骨架」相似程度，可有效识别变量改名、注释增删等
 * 表层抄袭；更深层的代码重构、逻辑等价变换则由大模型语义辅助分析补充识别。
 * </p>
 *
 * @author homework
 */
public final class CodeStructureAnalyzer {

    private CodeStructureAnalyzer() {
    }

    /** k-gram 窗口大小，用于结构指纹提取 */
    private static final int K_GRAM = 4;

    /** 结构 Token 序列相似度权重 */
    private static final double STRUCTURE_WEIGHT = 0.7;

    /** 函数调用关系相似度权重 */
    private static final double CALL_WEIGHT = 0.3;

    /** 块注释匹配（/* ... *&#47;） */
    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);

    /** 行注释匹配（// 或 # 开头到行尾） */
    private static final Pattern LINE_COMMENT = Pattern.compile("(//|#).*?(?=\\n|$)");

    /**
     * 词法分析正则：字符串字面量、数字、标识符、多字符运算符、单字符符号。
     */
    private static final Pattern LEXER_PATTERN = Pattern.compile(
            "\"(\\\\.|[^\"\\\\])*\"" +              // 双引号字符串
                    "|'(\\\\.|[^'\\\\])*'" +         // 单引号字符串
                    "|\\d+(\\.\\d+)?" +              // 数字
                    "|[A-Za-z_]\\w*" +               // 标识符/关键字
                    "|==|!=|<=|>=|&&|\\|\\||\\+\\+|--|->|::|>>|<<|\\+=|-=|\\*=|/=" + // 多字符运算符
                    "|[{}()\\[\\];,.<>+\\-*/%=&|!?:]" // 单字符符号
    );

    /**
     * 多语言通用关键字集合（Java / Python / C / C++ / JavaScript 等）。
     * 关键字保留原样以体现语法结构，非关键字标识符将被归一化为 ID。
     */
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char",
            "class", "const", "continue", "default", "do", "double", "else", "enum",
            "extends", "final", "finally", "float", "for", "goto", "if", "implements",
            "import", "instanceof", "int", "interface", "long", "native", "new", "package",
            "private", "protected", "public", "return", "short", "static", "strictfp",
            "super", "switch", "synchronized", "this", "throw", "throws", "transient",
            "try", "void", "volatile", "while",
            // Python
            "def", "elif", "except", "from", "global", "in", "is", "lambda", "none",
            "nonlocal", "not", "or", "pass", "raise", "with", "yield", "and", "as",
            "print", "self", "true", "false",
            // C / C++
            "auto", "register", "signed", "unsigned", "struct", "union", "typedef",
            "sizeof", "include", "define", "namespace", "template", "typename", "using",
            "virtual", "friend", "operator", "inline",
            // JavaScript
            "function", "var", "let", "const", "typeof", "instanceof", "undefined",
            "null", "async", "await", "export"
    ));

    /**
     * 计算两段代码的结构相似度（0.0-100.0）。
     *
     * @param codeA 第一段代码
     * @param codeB 第二段代码
     * @return 结构相似度百分比（0.0-100.0）
     */
    public static double calculateSimilarity(String codeA, String codeB) {
        if (codeA == null || codeB == null || codeA.trim().isEmpty() || codeB.trim().isEmpty()) {
            return 0.0;
        }

        // 1. 去注释
        String cleanA = removeComments(codeA);
        String cleanB = removeComments(codeB);

        // 2. 归一化 Token 序列（过滤变量名替换干扰）
        List<String> tokensA = normalizeTokens(cleanA);
        List<String> tokensB = normalizeTokens(cleanB);

        // 3. 结构相似度：k-gram 指纹 Jaccard
        double structureSim = jaccard(buildKGramSet(tokensA), buildKGramSet(tokensB));

        // 4. 函数调用关系相似度：调用名集合 Jaccard
        double callSim = jaccard(extractCallNames(cleanA), extractCallNames(cleanB));

        double similarity = structureSim * STRUCTURE_WEIGHT + callSim * CALL_WEIGHT;
        return similarity * 100.0;
    }

    /**
     * 去除代码中的注释（块注释与行注释）。
     *
     * @param code 源代码
     * @return 去除注释后的代码
     */
    public static String removeComments(String code) {
        String withoutBlock = BLOCK_COMMENT.matcher(code).replaceAll(" ");
        return LINE_COMMENT.matcher(withoutBlock).replaceAll(" ");
    }

    /**
     * 将代码归一化为反映语法结构的 Token 序列。
     * <p>
     * 关键字与符号保留原样，标识符归一化为 ID，字符串归一化为 STR，数字归一化为 NUM，
     * 从而消除变量名替换、字面量改写等表层干扰。
     * </p>
     *
     * @param code 去注释后的代码
     * @return 归一化 Token 序列
     */
    public static List<String> normalizeTokens(String code) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = LEXER_PATTERN.matcher(code);
        while (matcher.find()) {
            String token = matcher.group();
            char first = token.charAt(0);
            if (first == '"' || first == '\'') {
                tokens.add("STR");
            } else if (Character.isDigit(first)) {
                tokens.add("NUM");
            } else if (Character.isLetter(first) || first == '_') {
                tokens.add(KEYWORDS.contains(token.toLowerCase()) ? token.toLowerCase() : "ID");
            } else {
                tokens.add(token);
            }
        }
        return tokens;
    }

    /**
     * 提取代码中的函数/方法调用名集合（即标识符紧跟 '(' 的情况）。
     *
     * @param code 去注释后的代码
     * @return 被调用的函数/方法名集合（小写）
     */
    public static Set<String> extractCallNames(String code) {
        Set<String> calls = new HashSet<>();
        Matcher matcher = Pattern.compile("([A-Za-z_]\\w*)\\s*\\(").matcher(code);
        while (matcher.find()) {
            String name = matcher.group(1).toLowerCase();
            if (!KEYWORDS.contains(name)) {
                calls.add(name);
            }
        }
        return calls;
    }

    /**
     * 基于归一化 Token 序列构建 k-gram 指纹集合。
     *
     * @param tokens 归一化 Token 序列
     * @return k-gram 指纹集合
     */
    private static Set<String> buildKGramSet(List<String> tokens) {
        Set<String> grams = new HashSet<>();
        if (tokens.size() < K_GRAM) {
            // 序列过短时退化为整体序列作为单一指纹
            if (!tokens.isEmpty()) {
                grams.add(String.join(" ", tokens));
            }
            return grams;
        }
        for (int i = 0; i <= tokens.size() - K_GRAM; i++) {
            grams.add(String.join(" ", tokens.subList(i, i + K_GRAM)));
        }
        return grams;
    }

    /**
     * 计算两个集合的 Jaccard 相似系数。
     *
     * @param setA 集合 A
     * @param setB 集合 B
     * @return Jaccard 相似度（0.0-1.0）
     */
    private static double jaccard(Set<String> setA, Set<String> setB) {
        if (setA.isEmpty() && setB.isEmpty()) {
            return 0.0;
        }
        Set<String> intersection = new HashSet<>(setA);
        intersection.retainAll(setB);
        Set<String> union = new HashSet<>(setA);
        union.addAll(setB);
        if (union.isEmpty()) {
            return 0.0;
        }
        return (double) intersection.size() / union.size();
    }
}
