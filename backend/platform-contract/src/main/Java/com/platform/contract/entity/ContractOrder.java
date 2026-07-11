package com.platform.contract.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("contract_order")
public class ContractOrder {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("order_no")  // ← 改为这个
    private String orderNo;

    @TableField("user_id")
    private Long userId;

    private String symbol;

    private String side;

    private BigDecimal quantity;

    @TableField("entry_price")
    private BigDecimal entryPrice;

    @TableField("current_price")
    private BigDecimal currentPrice;

    @TableField("exit_price")
    private BigDecimal exitPrice;

    private Integer leverage;

    private BigDecimal margin;

    private BigDecimal pnl;

    private String status;

    @TableField("exit_time")
    private LocalDateTime exitTime;

    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}