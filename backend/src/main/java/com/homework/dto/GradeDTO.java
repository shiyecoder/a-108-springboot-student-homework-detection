package com.homework.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 评分数据传输对象（用于教师评分）
 */
@Data
public class GradeDTO {

    /** 提交记录ID */
    private Long submissionId;

    /** 评分分数 */
    private BigDecimal score;

    /** 教师评语 */
    private String comment;
}
