package com.platform.contract.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ContractUpdateRequest {
    private String title;
    private String content;
    private BigDecimal amount;
    private String remark;
}