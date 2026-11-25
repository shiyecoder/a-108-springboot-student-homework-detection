package com.homework.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一 API 响应结果封装类
 * <p>
 * 所有接口返回值都使用此类进行包装，保证前后端交互数据格式的一致性。
 * 包含三个核心字段：
 * - code: 状态码（200 表示成功，其他表示失败）
 * - message: 提示信息（成功或错误的描述文字）
 * - data: 响应数据（泛型，可以是任意类型的业务数据）
 * </p>
 *
 * @param <T> 响应数据的泛型类型
 * @author homework
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 状态码：200 表示成功 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    /**
     * 成功响应（无数据）
     * 适用于不需要返回具体数据的操作，如删除、更新等
     *
     * @param <T> 泛型类型
     * @return 成功的 Result 对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功响应（携带数据）
     * 适用于查询操作，将查询结果作为 data 返回
     *
     * @param data 响应数据
     * @param <T>  泛型类型
     * @return 携带数据的成功 Result 对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息 + 数据）
     * 适用于需要自定义成功提示信息的场景
     *
     * @param message 自定义提示信息
     * @param data    响应数据
     * @param <T>     泛型类型
     * @return 携带自定义消息和数据的成功 Result 对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 失败响应（仅消息）
     * 适用于业务逻辑校验失败等场景，返回错误提示信息
     *
     * @param message 错误提示信息
     * @param <T>     泛型类型
     * @return 失败的 Result 对象，状态码为 500
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应（自定义状态码 + 消息）
     * 适用于需要区分不同错误类型的场景（如 401 未授权、403 禁止访问等）
     *
     * @param code    自定义错误状态码
     * @param message 错误提示信息
     * @param <T>     泛型类型
     * @return 携带自定义状态码的失败 Result 对象
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
