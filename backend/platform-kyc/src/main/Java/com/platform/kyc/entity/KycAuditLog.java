package com.platform.kyc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("kyc_audit_log")
public class KycAuditLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long kycId;
    private Long userId;
    private Long auditorId;
    private String auditorName;
    private String action;
    private String status;
    private String remark;
    private String ip;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}