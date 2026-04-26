package com.novel.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class VipPurchaseDTO {
    private Long packageId;
    private BigDecimal amount;
}
