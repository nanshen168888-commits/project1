package com.platform.contract.dto;

import lombok.Data;

@Data
public class ContractSignRequest {
    private Long contractId;
    private Long userId;
    private String signType;
    private String remark;
}