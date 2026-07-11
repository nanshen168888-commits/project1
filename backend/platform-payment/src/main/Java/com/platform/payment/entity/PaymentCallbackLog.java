package com.platform.payment.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("payment_callback_log")
public class PaymentCallbackLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;
    private String transactionId;
    private String callbackData;
    private String status;
    private String errorMsg;
    private String ip;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}