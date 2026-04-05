package com.novel.common.enums;

public class StatusEnum {
    public static final int NORMAL = 1;
    public static final int DISABLED = 0;

    public static final int NOVEL_PENDING = 0;
    public static final int NOVEL_APPROVED = 1;
    public static final int NOVEL_REJECTED = 2;
    public static final int NOVEL_DOWN = 3;
    public static final int NOVEL_ONLINE = 4;

    public static final int CHAPTER_PENDING = 0;
    public static final int CHAPTER_APPROVED = 1;
    public static final int CHAPTER_REJECTED = 2;

    public static final int APPLY_PENDING = 0;
    public static final int APPLY_APPROVED = 1;
    public static final int APPLY_REJECTED = 2;

    public static final int WITHDRAWAL_PENDING = 0;
    public static final int WITHDRAWAL_APPROVED = 1;
    public static final int WITHDRAWAL_REJECTED = 2;

    public static final int PURCHASE_UNPAID = 0;
    public static final int PURCHASE_PAID = 1;
    public static final int PURCHASE_CANCELLED = 2;
    public static final int PURCHASE_REFUNDED = 3;
}
