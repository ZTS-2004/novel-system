package com.novel.common;

import com.novel.common.enums.ErrorCode;
import com.novel.exception.BizException;

import java.math.BigDecimal;

public final class ValidationUtil {

    private ValidationUtil() {}

    private static final BigDecimal MAX_RECHARGE_AMOUNT = new BigDecimal("10000");
    private static final BigDecimal MIN_RECHARGE_AMOUNT = new BigDecimal("1");
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_CONTENT_LENGTH = 50000;
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_INTRO_LENGTH = 2000;
    private static final int MAX_COMMENT_LENGTH = 1000;
    private static final int MAX_PEN_NAME_LENGTH = 20;
    private static final int MIN_PEN_NAME_LENGTH = 2;

    public static void validatePagination(Integer page, Integer size) {
        if (page != null && page < 1) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
        if (size != null && (size < 1 || size > MAX_PAGE_SIZE)) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
    }

    public static int sanitizePage(Integer page) {
        return page == null || page < 1 ? 1 : page;
    }

    public static int sanitizeSize(Integer size) {
        if (size == null || size < 1) return 20;
        return Math.min(size, MAX_PAGE_SIZE);
    }

    public static void validateRechargeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(MIN_RECHARGE_AMOUNT) < 0 || amount.compareTo(MAX_RECHARGE_AMOUNT) > 0) {
            throw new BizException(ErrorCode.INVALID_AMOUNT);
        }
    }

    public static void validateContent(String content) {
        if (content != null && content.length() > MAX_CONTENT_LENGTH) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
    }

    public static void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
    }

    public static void validateIntro(String intro) {
        if (intro != null && intro.length() > MAX_INTRO_LENGTH) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
    }

    public static void validateComment(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
        if (content.length() > MAX_COMMENT_LENGTH) {
            throw new BizException(ErrorCode.VALIDATION_ERROR);
        }
    }

    public static void validatePenName(String penName) {
        if (penName == null || penName.trim().isEmpty()) {
            throw new BizException(ErrorCode.PEN_NAME_REQUIRED);
        }
        if (penName.trim().length() < MIN_PEN_NAME_LENGTH || penName.trim().length() > MAX_PEN_NAME_LENGTH) {
            throw new BizException(ErrorCode.PEN_NAME_LENGTH_INVALID);
        }
    }
}
