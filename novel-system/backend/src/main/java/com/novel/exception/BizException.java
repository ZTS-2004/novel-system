package com.novel.exception;

import com.novel.common.enums.ErrorCode;
import lombok.Getter;

/**
 * 业务异常类
 */
@Getter
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 业务错误码 */
    private final int code;

    /**
     * 使用自定义错误码和消息构造
     */
    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 使用默认500错误码构造
     */
    public BizException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 使用ErrorCode枚举构造
     */
    public BizException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    /**
     * 使用ErrorCode枚举和自定义消息构造
     */
    public BizException(ErrorCode errorCode, String message) {
        super(message);
        this.code = errorCode.getCode();
    }

    /**
     * 使用ErrorCode枚举和占位符参数构造
     * 支持 {0}, {1}, {2} 等占位符格式
     */
    public BizException(ErrorCode errorCode, Object... args) {
        super(formatMessage(errorCode.getMessage(), args));
        this.code = errorCode.getCode();
    }

    /**
     * 格式化消息中的占位符
     * 将 {0}, {1}, {2} 等替换为实际参数值
     */
    private static String formatMessage(String message, Object... args) {
        if (args == null || args.length == 0) {
            return message;
        }
        String result = message;
        for (int i = 0; i < args.length; i++) {
            result = result.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return result;
    }
}