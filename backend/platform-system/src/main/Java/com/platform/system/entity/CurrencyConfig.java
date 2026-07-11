package com.platform.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("currency_config")
public class CurrencyConfig {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String symbol;
    private String name;
    private BigDecimal price;
    private BigDecimal change24h;
    private String status;  // active / paused
    private String leverageOptions;
    private Integer sortOrder;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}