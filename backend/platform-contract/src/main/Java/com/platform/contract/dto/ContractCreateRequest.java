package com.platform.contract.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ContractCreateRequest {
    private String title;
    private String content;
    private Long partyA;
    private Long partyB;
    private String partyAName;
    private String partyBName;
    private BigDecimal amount;
    private String remark;
}