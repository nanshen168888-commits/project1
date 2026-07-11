package com.platform.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.system.dto.ConfigRequest;
import com.platform.system.dto.ConfigUpdateRequest;
import com.platform.system.dto.SystemInfoResponse;
import com.platform.system.entity.SystemConfig;

import java.util.Map;

public interface SystemService extends IService<SystemConfig> {

    /**
     * 获取系统配置
     */
    SystemConfig getConfig(String configKey);

    /**
     * 获取配置值
     */
    String getConfigValue(String configKey, String defaultValue);

    /**
     * 更新系统配置
     */
    boolean updateConfig(String configKey, ConfigUpdateRequest request);

    /**
     * 创建系统配置
     */
    boolean createConfig(ConfigRequest request);

    /**
     * 获取配置列表
     */
    Map<String, Object> getConfigList(String group);

    /**
     * 获取系统信息
     */
    SystemInfoResponse getSystemInfo();

    /**
     * 获取系统统计
     */
    Map<String, Object> getSystemStats();

    /**
     * 刷新配置缓存
     */
    boolean refreshCache();
}