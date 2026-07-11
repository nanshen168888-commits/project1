package com.platform.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("email_log")
public class EmailLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String toEmail;
    private String toName;
    private String subject;
    private String content;
    private String status;
    private String errorMsg;
    private LocalDateTime sendTime;
    private Integer retryCount;
    private String type;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}