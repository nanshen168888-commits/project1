package com.platform.payment.dto;

import lombok.Data;

@Data
public class CallbackRequest {
    private String orderNo;
    private String transactionId;
    private String status;
    private String data;
}