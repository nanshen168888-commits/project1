package com.platform.contract.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("contract")
public class Contract {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String contractNo;
    private String title;
    private String content;
    private Long partyA;
    private String partyAName;
    private Long partyB;
    private String partyBName;
    private BigDecimal amount;
    private String status;
    private LocalDateTime signTime;
    private LocalDateTime effectiveTime;
    private LocalDateTime expireTime;
    private String remark;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}