package com.platform.wallet.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RechargeRequest {
    private Long userId;
    private BigDecimal amount;
    private String currency;
    private String remark;
}