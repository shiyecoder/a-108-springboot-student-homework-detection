package com.homework.util;

import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期时间工具类
 * <p>
 * 提供日期格式化和解析的常用方法。
 * 系统中统一使用以下日期格式：
 * - 日期时间格式：yyyy-MM-dd HH:mm:ss（如 2026-03-28 14:30:00）
 * - 日期格式：yyyy-MM-dd（如 2026-03-28）
 * </p>
 * <p>
 * 注意：SimpleDateFormat 是线程不安全的，此工具类在每次调用时创建新的实例，
 * 避免多线程环境下的数据错乱问题。
 * </p>
 *
 * @author homework
 */
@Slf4j
public class DateUtil {

    /** 日期时间格式模板 */
    private static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 日期格式模板 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 私有构造方法，防止实例化工具类
     */
    private DateUtil() {
    }

    /**
     * 将日期对象格式化为日期时间字符串
     * <p>
     * 输出格式：yyyy-MM-dd HH:mm:ss
     * 示例：2026-03-28 14:30:00
     * </p>
     *
     * @param date 日期对象
     * @return 格式化后的日期时间字符串，date 为 null 时返回 null
     */
    public static String formatDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(DATETIME_PATTERN).format(date);
    }

    /**
     * 将日期对象格式化为日期字符串（不含时间部分）
     * <p>
     * 输出格式：yyyy-MM-dd
     * 示例：2026-03-28
     * </p>
     *
     * @param date 日期对象
     * @return 格式化后的日期字符串，date 为 null 时返回 null
     */
    public static String formatDate(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(DATE_PATTERN).format(date);
    }

    /**
     * 将日期时间字符串解析为日期对象
     * <p>
     * 输入格式：yyyy-MM-dd HH:mm:ss
     * 示例：将 "2026-03-28 14:30:00" 解析为对应的 Date 对象
     * </p>
     *
     * @param str 日期时间字符串
     * @return 解析后的日期对象，解析失败或 str 为 null 时返回 null
     */
    public static Date parseDateTime(String str) {
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            return new SimpleDateFormat(DATETIME_PATTERN).parse(str);
        } catch (ParseException e) {
            log.error("日期时间解析失败，输入值: {}，期望格式: {}", str, DATETIME_PATTERN, e);
            return null;
        }
    }
}
