package com.platform.kyc.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("kyc_info")
public class KycInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String realName;
    private String idCardNo;
    private String idCardFront;
    private String idCardBack;
    private String selfiePhoto;
    private String country;
    private String nationality;
    private String gender;
    private LocalDate birthDate;
    private String address;
    private String status;
    private String rejectReason;
    private LocalDateTime submitTime;
    private LocalDateTime auditTime;
    private Long auditorId;
    private String auditorName;
    private String remark;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}