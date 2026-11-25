package com.homework.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 全局异常处理器
 * <p>
 * 使用 @RestControllerAdvice 注解实现全局异常捕获与统一处理。
 * 当 Controller 层抛出异常时，会被此处理器拦截并返回统一格式的错误响应，
 * 避免将系统内部异常信息直接暴露给前端用户，同时记录异常日志便于排查问题。
 * </p>
 * <p>
 * 处理的异常类型：
 * 1. MaxUploadSizeExceededException - 文件上传大小超出限制
 * 2. RuntimeException - 业务运行时异常（通常是主动抛出的业务校验异常）
 * 3. Exception - 其他未预期的系统异常（兜底处理）
 * </p>
 *
 * @author homework
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理文件上传大小超出限制异常
     * <p>
     * 当上传的文件大小超过 application.yml 中配置的 max-file-size 或 max-request-size 时触发。
     * 返回友好的错误提示信息，告知用户文件过大。
     * </p>
     *
     * @param e 文件大小超限异常
     * @return 统一错误响应
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result<?> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.error("文件上传大小超出限制: {}", e.getMessage());
        return Result.error("文件大小超出限制");
    }

    /**
     * 处理业务运行时异常
     * <p>
     * 捕获 RuntimeException 及其子类异常。在业务逻辑中，
     * 当校验不通过时通常会主动抛出 RuntimeException 携带错误信息，
     * 此处将异常消息提取出来作为错误提示返回给前端。
     * </p>
     *
     * @param e 运行时异常
     * @return 统一错误响应，携带异常中的错误信息
     */
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("业务异常: {}", e.getMessage(), e);
        return Result.error(e.getMessage());
    }

    /**
     * 处理所有未被上述方法捕获的异常（兜底处理）
     * <p>
     * 当发生未预期的系统异常时（如数据库连接失败、空指针等），
     * 返回通用的"系统异常"提示，避免将敏感的系统内部信息暴露给用户。
     * 同时将完整的异常堆栈记录到日志中，便于开发人员排查问题。
     * </p>
     *
     * @param e 未预期的异常
     * @return 统一错误响应，提示"系统异常"
     */
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常: {}", e.getMessage(), e);
        return Result.error("系统异常");
    }
}
