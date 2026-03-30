package com.novel.exception;

import com.novel.common.Result;
import com.novel.common.enums.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    private int mapToHttpStatus(int bizCode) {
        if (bizCode >= 200 && bizCode < 300) return HttpStatus.OK.value();
        if (bizCode >= 400) {
            if (bizCode == 400) return HttpStatus.BAD_REQUEST.value();
            if (bizCode == 401) return HttpStatus.UNAUTHORIZED.value();
            if (bizCode == 403) return HttpStatus.FORBIDDEN.value();
            if (bizCode == 404) return HttpStatus.NOT_FOUND.value();
            if (bizCode == 409) return HttpStatus.CONFLICT.value();
            if (bizCode == 410) return HttpStatus.GONE.value();
            if (bizCode == 422) return HttpStatus.UNPROCESSABLE_ENTITY.value();
            return HttpStatus.BAD_REQUEST.value();
        }
        return HttpStatus.OK.value();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.warn("参数绑定失败: {}", message);
        return Result.error(ErrorCode.VALIDATION_ERROR, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<?> handleTypeMismatchException(MethodArgumentTypeMismatchException e) {
        String message = String.format("参数 '%s' 类型错误，期望值类型: %s", e.getName(), e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "未知");
        log.warn("参数类型不匹配: {}", message);
        return Result.error(400, message);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<?> handleException(Exception e) {
        log.error("系统内部错误", e);
        return Result.error(ErrorCode.INTERNAL_ERROR, "系统内部错误");
    }
}