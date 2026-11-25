package com.homework.util;

/**
 * 向量相似度工具类
 * <p>
 * 提供语义特征向量之间的相似度计算能力，是文档抄袭检测（D-02）与
 * 图片抄袭检测（D-04）流程中「向量相似度计算」环节的核心实现。
 * </p>
 *
 * @author homework
 */
public final class VectorUtil {

    private VectorUtil() {
    }

    /**
     * 计算两个向量的余弦相似度。
     * <p>
     * 余弦相似度公式：cos(θ) = (A·B) / (|A| × |B|)，取值范围 [-1, 1]，
     * 语义特征向量场景下通常落在 [0, 1] 区间。
     * </p>
     *
     * @param vectorA 向量 A
     * @param vectorB 向量 B
     * @return 余弦相似度（0.0-1.0），向量为空或维度不一致时返回 0.0
     */
    public static double cosineSimilarity(double[] vectorA, double[] vectorB) {
        if (vectorA == null || vectorB == null
                || vectorA.length == 0 || vectorB.length == 0
                || vectorA.length != vectorB.length) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < vectorA.length; i++) {
            dotProduct += vectorA[i] * vectorB[i];
            normA += vectorA[i] * vectorA[i];
            normB += vectorB[i] * vectorB[i];
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        double similarity = dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
        // 修正浮点误差，限制在 [0, 1]
        if (similarity < 0.0) {
            similarity = 0.0;
        } else if (similarity > 1.0) {
            similarity = 1.0;
        }
        return similarity;
    }

    /**
     * 将余弦相似度（0.0-1.0）转换为百分比相似度（0.0-100.0）。
     *
     * @param vectorA 向量 A
     * @param vectorB 向量 B
     * @return 相似度百分比（0.0-100.0）
     */
    public static double cosineSimilarityPercent(double[] vectorA, double[] vectorB) {
        return cosineSimilarity(vectorA, vectorB) * 100.0;
    }
}
