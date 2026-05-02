package com.novel.exception;

import com.novel.common.Result;
import com.novel.common.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 处理业务异常
     */
    @ExceptionHandler(BizException.class)
    public ResponseEntity<Result<?>> handleBizException(BizException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        if (e.getCode() == 0) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error(ErrorCode.INTERNAL_ERROR, e.getMessage()));
        }
        int httpStatus = mapToHttpStatus(e.getCode());
        return ResponseEntity.status(httpStatus)
                .body(Result.error(e.getCode(), e.getMessage()));
    }

    /**
     * 将业务错误码映射为HTTP状态码
     */
    private int mapToHttpStatus(int bizCode) {
        // 2xx 成功状态
        if (bizCode >= 200 && bizCode < 300) return HttpStatus.OK.value();

        // 认证相关错误码
        if (isAuthErrorCode(bizCode)) return HttpStatus.UNAUTHORIZED.value();

        // 标准HTTP状态码
        if (bizCode == 403) return HttpStatus.FORBIDDEN.value();
        if (bizCode == 404) return HttpStatus.NOT_FOUND.value();
        if (bizCode == 409) return HttpStatus.CONFLICT.value();
        if (bizCode == 410) return HttpStatus.GONE.value();
        if (bizCode == 422) return HttpStatus.UNPROCESSABLE_ENTITY.value();
        if (bizCode == 429) return HttpStatus.TOO_MANY_REQUESTS.value();

        // 1xxx 业务错误码（客户端错误）
        if (bizCode >= 1000 && bizCode < 2000) return HttpStatus.BAD_REQUEST.value();

        // 2xxx/3xxx/4xxx 业务错误码（客户端错误）
        if (bizCode >= 2000 && bizCode < 5000) return HttpStatus.BAD_REQUEST.value();

        // 其他默认处理
        if (bizCode >= 500) return HttpStatus.INTERNAL_SERVER_ERROR.value();
        return HttpStatus.OK.value();
    }

    /**
     * 判断是否为认证相关错误码
     */
    private boolean isAuthErrorCode(int bizCode) {
        return bizCode == 401
                || bizCode == 1001  // INVALID_CREDENTIALS
                || bizCode == 1002  // USER_DISABLED
                || bizCode == 1003  // TOKEN_EXPIRED
                || bizCode == 1004  // TOKEN_INVALID
                || bizCode == 1005  // USER_NOT_FOUND
                || bizCode == 1007  // ACCOUNT_LOCKED
                || bizCode == 1008; // LOGIN_FAILED_TOO_MANY
    }

    /**
     * 处理 @RequestBody 参数校验失败
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理 @Validated 方法参数校验失败（如 @PathVariable、@RequestParam）
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleConstraintViolation(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理参数绑定失败
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数绑定失败: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleTypeMismatchException(MethodArgumentTypeMismatchException e) {
        String message = String.format("参数 '%s' 类型错误，期望值类型: %s",
                e.getName(),
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "未知");
        log.warn("参数类型不匹配: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    /**
     * 处理请求体解析失败
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败: {}", e.getMessage());
        return Result.error(ErrorCode.BAD_REQUEST, "请求体格式错误或为空");
    }

    /**
     * 处理缺少必要请求参数
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("缺少必要参数: {}", e.getParameterName());
        return Result.error(ErrorCode.BAD_REQUEST, "缺少必要参数: " + e.getParameterName());
    }

    /**
     * 处理不支持的HTTP请求方法
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<?> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持: {}", e.getMethod());
        return Result.error(405, "请求方法不支持: " + e.getMethod());
    }

    /**
     * 处理不支持的媒体类型
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<?> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException e) {
        log.warn("媒体类型不支持: {}", e.getContentType());
        return Result.error(415, "不支持的媒体类型");
    }

    /**
     * 处理接口不存在
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<?> handleNotFound(NoHandlerFoundException e) {
        log.warn("接口不存在: {} {}", e.getHttpMethod(), e.getRequestURL());
        return Result.error(ErrorCode.NOT_FOUND, "接口不存在");
    }

    /**
     * 处理数据库唯一键冲突
     */
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Result<?> handleDuplicateKey(DuplicateKeyException e) {
        log.warn("数据库唯一键冲突: {}", e.getMessage());
        return Result.error(ErrorCode.CONFLICT, "数据已存在，请勿重复操作");
    }

    /**
     * 处理非法参数
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleIllegalArgument(IllegalArgumentException e) {
        log.warn("非法参数: {}", e.getMessage());
        return Result.error(ErrorCode.BAD_REQUEST, e.getMessage() != null ? e.getMessage() : "参数错误");
    }

    /**
     * 处理空指针异常
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleNullPointer(NullPointerException e) {
        log.error("空指针异常", e);
        return Result.error(ErrorCode.INTERNAL_ERROR, "系统内部错误");
    }

    /**
     * 兜底处理所有未捕获异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("系统内部错误: {}", e.getClass().getName(), e);
        return Result.error(ErrorCode.INTERNAL_ERROR, "系统内部错误");
    }
}