package com.platform.system.dto;

import lombok.Data;

@Data
public class ConfigRequest {
    private String configKey;
    private String configValue;
    private String configGroup;
    private String configType;
    private String description;
    private Integer isSystem;
    private Integer isPublic;
    private Integer sort;
}