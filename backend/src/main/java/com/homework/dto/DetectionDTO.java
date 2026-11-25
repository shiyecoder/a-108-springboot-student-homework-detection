package com.homework.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 抄袭检测请求数据传输对象
 */
@Data
public class DetectionDTO {

    /** 作业ID */
    private Long assignmentId;

    /** 相似度阈值（超过此值判定为疑似抄袭） */
    private BigDecimal threshold;
}
