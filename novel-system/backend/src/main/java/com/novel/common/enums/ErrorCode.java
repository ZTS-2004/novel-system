package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    SUCCESS(200, "操作成功"),
    CREATED(201, "资源创建成功"),
    NO_CONTENT(204, "操作成功，无返回内容"),

    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    GONE(410, "资源已下架"),
    VALIDATION_ERROR(422, "数据验证失败"),

    INTERNAL_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    INVALID_CREDENTIALS(1001, "用户名或密码错误"),
    USER_DISABLED(1002, "用户已被禁用"),
    TOKEN_EXPIRED(1003, "Token已过期"),
    TOKEN_INVALID(1004, "Token无效"),
    USER_NOT_FOUND(1005, "用户不存在"),
    USERNAME_EXISTS(1006, "用户名已存在"),

    NOVEL_NOT_FOUND(2001, "小说不存在"),
    NOVEL_OFFLINE(2002, "小说已下架"),
    NOVEL_PENDING_REVIEW(2003, "小说待审核"),
    CHAPTER_NOT_FOUND(3001, "章节不存在"),
    CHAPTER_NOT_BELONG(3001, "该章节不属于该小说"),
    CHAPTER_OFFLINE(3002, "章节已下架"),
    CHAPTER_PENDING_REVIEW(3003, "章节待审核"),

    INSUFFICIENT_BALANCE(4001, "余额不足"),
    PURCHASE_FAILED(4002, "购买失败"),
    RECHARGE_FAILED(4003, "充值失败"),
    WITHDRAWAL_PENDING(4004, "提现申请已提交"),
    WITHDRAWAL_INSUFFICIENT(4005, "可提现余额不足"),
    CHAPTER_WORD_COUNT_INSUFFICIENT(4007, "章节字数不足1000字，无法发布"),

    AUTHOR_NOT_APPROVED(5001, "作者资格未审核通过"),
    AUTHOR_APPLY_PENDING(5002, "作者申请待审核"),
    AUTHOR_APPLY_REJECTED(5003, "作者申请被拒绝"),
    NOVEL_NOT_BELONG_TO_AUTHOR(5004, "该小说不属于当前作者"),

    FAVORITE_EXISTS(6001, "已收藏该小说"),
    FAVORITE_NOT_EXISTS(6002, "未收藏该小说"),
    COMMENT_NOT_FOUND(7001, "评论不存在"),
    COMMENT_CANNOT_DELETE(7002, "无权删除该评论"),

    AI_SERVICE_UNAVAILABLE(8001, "AI服务暂时不可用"),
    AI_EXPAND_FAILED(8002, "AI扩写失败"),

    FILE_UPLOAD_FAILED(9001, "文件上传失败"),
    FILE_TYPE_NOT_ALLOWED(9002, "文件类型不允许"),
    FILE_SIZE_EXCEEDED(9003, "文件大小超出限制"),

    CHAPTER_NOT_APPROVED(3010, "章节暂未通过审核，无法购买"),
    CHAPTER_FREE(3011, "免费试读章节无需购买"),
    ALREADY_PURCHASED(4010, "您已购买该内容"),
    BALANCE_UPDATE_FAILED(5010, "余额更新失败，请重试"),
    INVALID_AMOUNT(4020, "金额参数无效");

    private final int code;
    private final String message;
}
