package com.platform.system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemInfoResponse {
    private String serverName;
    private String serverVersion;
    private String javaVersion;
    private String osName;
    private String osVersion;
    private long uptime;
    private long freeMemory;
    private long totalMemory;
    private long maxMemory;
}