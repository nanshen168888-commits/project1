package com.platform.kyc.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KycStatusResponse {
    private Long id;
    private Long userId;
    private String realName;
    private String status;
    private String rejectReason;
    private String submitTime;
}