package com.platform.system.dto;

import lombok.Data;

@Data
public class ConfigUpdateRequest {
    private String configValue;
    private String description;
    private Integer isPublic;
    private Integer sort;
}