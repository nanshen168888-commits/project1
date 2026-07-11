package com.platform.controller;

import com.platform.system.dto.ConfigRequest;
import com.platform.system.dto.ConfigUpdateRequest;
import com.platform.system.dto.SystemInfoResponse;
import com.platform.system.entity.SystemConfig;
import com.platform.system.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
@Tag(name = "系统管理", description = "系统配置、信息、统计相关API")
public class SystemController {

    private final SystemService systemService;

    @GetMapping("/config/{configKey}")
    @Operation(summary = "获取系统配置")
    public Map<String, Object> getConfig(
            @Parameter(description = "配置键", required = true, example = "site.name")
            @PathVariable String configKey) {
        Map<String, Object> result = new HashMap<>();
        SystemConfig config = systemService.getConfig(configKey);
        if (config != null) {
            result.put("code", 200);
            result.put("success", true);
            result.put("data", config);
            result.put("message", "查询成功");
        } else {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", "配置不存在");
        }
        return result;
    }

    @GetMapping("/config/value/{configKey}")
    @Operation(summary = "获取配置值")
    public Map<String, Object> getConfigValue(
            @Parameter(description = "配置键", required = true, example = "site.name")
            @PathVariable String configKey,
            @RequestParam(required = false) String defaultValue) {
        Map<String, Object> result = new HashMap<>();
        String value = systemService.getConfigValue(configKey, defaultValue);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", value);
        result.put("message", "查询成功");
        return result;
    }

    @GetMapping("/config/list")
    @Operation(summary = "获取配置列表")
    public Map<String, Object> getConfigList(
            @RequestParam(required = false) String group) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = systemService.getConfigList(group);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }

    @PostMapping("/config")
    @Operation(summary = "创建系统配置")
    public Map<String, Object> createConfig(@RequestBody ConfigRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = systemService.createConfig(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "创建成功" : "创建失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/config/{configKey}")
    @Operation(summary = "更新系统配置")
    public Map<String, Object> updateConfig(
            @Parameter(description = "配置键", required = true, example = "site.name")
            @PathVariable String configKey,
            @RequestBody ConfigUpdateRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = systemService.updateConfig(configKey, request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "更新成功" : "更新失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/config/refresh")
    @Operation(summary = "刷新配置缓存")
    public Map<String, Object> refreshCache() {
        Map<String, Object> result = new HashMap<>();
        boolean success = systemService.refreshCache();
        result.put("code", success ? 200 : 500);
        result.put("success", success);
        result.put("message", success ? "刷新成功" : "刷新失败");
        return result;
    }

    @GetMapping("/info")
    @Operation(summary = "获取系统信息")
    public Map<String, Object> getSystemInfo() {
        Map<String, Object> result = new HashMap<>();
        SystemInfoResponse info = systemService.getSystemInfo();
        result.put("code", 200);
        result.put("success", true);
        result.put("data", info);
        result.put("message", "查询成功");
        return result;
    }

    @GetMapping("/stats")
    @Operation(summary = "获取系统统计")
    public Map<String, Object> getSystemStats() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> stats = systemService.getSystemStats();
        result.put("code", 200);
        result.put("success", true);
        result.put("data", stats);
        result.put("message", "查询成功");
        return result;
    }
}