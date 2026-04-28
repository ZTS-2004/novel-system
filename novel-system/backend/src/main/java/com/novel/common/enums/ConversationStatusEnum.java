package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * AI会话状态枚举
 */
@Getter
@AllArgsConstructor
public enum ConversationStatusEnum {
    ACTIVE(0, "进行中"),
    CLOSED(1, "已结束"),
    TRANSFERRED(2, "已转人工");

    private final int code;
    private final String description;
}
