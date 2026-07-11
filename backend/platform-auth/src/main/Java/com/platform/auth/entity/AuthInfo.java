package com.platform.auth.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("auth_info")
public class AuthInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private String username;
    private String password;
    private String lastLoginIp;
    private LocalDateTime lastLoginTime;
    private Integer loginCount;
    private Integer isLocked;

    @TableLogic
    private Integer isDeleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}