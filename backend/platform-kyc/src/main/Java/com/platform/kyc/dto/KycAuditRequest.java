package com.platform.kyc.dto;

import lombok.Data;

@Data
public class KycAuditRequest {
    private Long kycId;
    private Long auditorId;
    private String auditorName;
    private String action;  // APPROVE 或 REJECT
    private String rejectReason;
    private String remark;
}