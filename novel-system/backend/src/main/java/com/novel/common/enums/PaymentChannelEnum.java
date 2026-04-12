package com.novel.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentChannelEnum {
    BALANCE("BALANCE", "余额支付", 0),
    ALIPAY("ALIPAY", "支付宝", 1),
    WECHAT("WECHAT", "微信支付", 2),
    BANK_CARD("BANK_CARD", "银行卡", 3);

    private final String code;
    private final String description;
    private final int sortOrder;

    public static PaymentChannelEnum fromCode(String code) {
        if (code == null) return null;
        for (PaymentChannelEnum channel : values()) {
            if (channel.code.equals(code)) {
                return channel;
            }
        }
        return null;
    }
}
