package com.platform.contract.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("contract_sign_log")
public class ContractSignLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contractId;
    private String contractNo;
    private Long userId;
    private String userName;
    private String signType;
    private String signStatus;
    private LocalDateTime signTime;
    private String ip;
    private String remark;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}