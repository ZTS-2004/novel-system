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
    NOVEL_TITLE_DUPLICATE(2004, "您已创建同名小说"),
    CHAPTER_NOT_FOUND(3001, "章节不存在"),
    CHAPTER_NOT_BELONG(3002, "该章节不属于该小说"),
    CHAPTER_OFFLINE(3003, "章节已下架"),
    CHAPTER_PENDING_REVIEW(3004, "章节待审核"),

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
    INVALID_AMOUNT(4020, "金额参数无效"),

    ADMIN_CREDENTIALS_INVALID(1010, "管理员账号不正确"),
    SEARCH_KEYWORD_TOO_SHORT(4011, "搜索关键词至少需要2个字符"),
    NOVEL_NO_APPROVED_CHAPTERS(4012, "小说暂无已审核通过的章节"),
    NOVEL_ALREADY_ONLINE(4013, "小说已处于上架状态"),
    NOVEL_NOT_APPROVED(4014, "小说尚未审核"),
    NOVEL_REVIEW_REJECTED(4015, "小说审核未通过"),
    NOVEL_NO_CHAPTERS(4016, "小说暂无章节内容"),
    NOVEL_DELETE_NOT_ALLOWED(4017, "只能删除已拒绝或已下架的小说"),
    CHAPTER_DELETE_NOT_ALLOWED(4018, "只能删除已拒绝的章节"),
    CHAPTER_ALREADY_OFFLINE(4019, "章节已下架"),
    USER_DELETE_NOT_ALLOWED(4021, "只能删除已禁用的用户"),
    ORDER_NOT_FOUND(4022, "订单不存在"),
    ORDER_ALREADY_REFUNDED(4023, "订单已退款，请勿重复操作"),
    ORDER_ALREADY_CANCELLED(4024, "订单已取消，无法退款"),
    RECHARGE_ORDER_NOT_FOUND(4025, "充值订单不存在"),
    RECHARGE_ORDER_PENDING(4026, "充值订单待处理，无法直接退款"),
    RECHARGE_ORDER_COMPLETED(4027, "充值订单已完成，无法取消"),
    RECHARGE_ORDER_ALREADY_CANCELLED(4028, "充值订单已取消，请勿重复操作"),
    REVIEW_ALREADY_PROCESSED(4029, "该申请已审核，不可重复操作"),
    REJECT_REASON_REQUIRED(4030, "拒绝申请必须填写拒绝理由"),
    REJECT_REASON_TOO_LONG(4031, "拒绝理由不能超过500字"),
    COMMENT_ID_REQUIRED(4032, "评论ID不能为空"),
    COMMENT_ID_LIST_REQUIRED(4033, "评论ID列表不能为空"),
    COMMENT_ALREADY_LIKED(4034, "已点赞过此评论"),
    COMMENT_NOT_LIKED(4035, "未点赞过此评论"),
    PEN_NAME_REQUIRED(4036, "笔名不能为空"),
    PEN_NAME_LENGTH_INVALID(4037, "笔名长度必须在2-20个字符之间"),
    ALREADY_AUTHOR(4038, "您已经是作者或管理员，无需申请"),
    AUTHOR_APPLY_EXISTS(4039, "已有待审核的申请"),
    ORDER_DELETE_NOT_ALLOWED(4040, "只能删除已退款的订单"),
    CHAPTER_NOT_BELONG_NOVEL(4041, "章节不属于该小说"),
    RATE_LIMIT_EXCEEDED(429, "请求过于频繁，请稍后再试"),
    ACCOUNT_LOCKED(1007, "账号已被锁定，请{0}分钟后再试"),
    LOGIN_FAILED_TOO_MANY(1008, "登录失败次数过多，账号已被临时锁定");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
