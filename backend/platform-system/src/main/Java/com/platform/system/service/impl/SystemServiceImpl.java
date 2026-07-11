package com.platform.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.system.dto.ConfigRequest;
import com.platform.system.dto.ConfigUpdateRequest;
import com.platform.system.dto.SystemInfoResponse;
import com.platform.system.entity.SystemConfig;
import com.platform.system.mapper.SystemConfigMapper;
import com.platform.system.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class SystemServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemService {

    private final SystemConfigMapper systemConfigMapper;

    // 简单的缓存
    private final Map<String, String> configCache = new ConcurrentHashMap<>();

    @Override
    public SystemConfig getConfig(String configKey) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, configKey);
        return systemConfigMapper.selectOne(wrapper);
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        // 先从缓存获取
        if (configCache.containsKey(configKey)) {
            return configCache.get(configKey);
        }

        SystemConfig config = getConfig(configKey);
        if (config != null) {
            configCache.put(configKey, config.getConfigValue());
            return config.getConfigValue();
        }
        return defaultValue;
    }

    @Override
    @Transactional
    public boolean updateConfig(String configKey, ConfigUpdateRequest request) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, configKey);
        SystemConfig config = systemConfigMapper.selectOne(wrapper);

        if (config == null) {
            throw new RuntimeException("配置不存在");
        }

        if (request.getConfigValue() != null) {
            config.setConfigValue(request.getConfigValue());
        }
        if (request.getDescription() != null) {
            config.setDescription(request.getDescription());
        }
        if (request.getIsPublic() != null) {
            config.setIsPublic(request.getIsPublic());
        }
        if (request.getSort() != null) {
            config.setSort(request.getSort());
        }

        boolean updated = systemConfigMapper.updateById(config) > 0;

        if (updated) {
            // 更新缓存
            configCache.put(configKey, config.getConfigValue());
        }

        return updated;
    }

    @Override
    @Transactional
    public boolean createConfig(ConfigRequest request) {
        // 检查是否已存在
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, request.getConfigKey());
        if (systemConfigMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("配置键已存在");
        }

        SystemConfig config = new SystemConfig();
        config.setConfigKey(request.getConfigKey());
        config.setConfigValue(request.getConfigValue());
        config.setConfigGroup(request.getConfigGroup());
        config.setConfigType(request.getConfigType() != null ? request.getConfigType() : "STRING");
        config.setDescription(request.getDescription());
        config.setIsSystem(request.getIsSystem() != null ? request.getIsSystem() : 0);
        config.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : 1);
        config.setSort(request.getSort() != null ? request.getSort() : 0);

        return systemConfigMapper.insert(config) > 0;
    }

    @Override
    public Map<String, Object> getConfigList(String group) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        if (group != null && !group.isEmpty()) {
            wrapper.eq(SystemConfig::getConfigGroup, group);
        }
        wrapper.orderByAsc(SystemConfig::getSort)
                .orderByAsc(SystemConfig::getConfigKey);

        List<SystemConfig> list = systemConfigMapper.selectList(wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("count", list.size());
        return result;
    }

    @Override
    public SystemInfoResponse getSystemInfo() {
        Runtime runtime = Runtime.getRuntime();
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();

        return new SystemInfoResponse(
                runtimeMXBean.getName(),
                System.getProperty("java.version"),
                System.getProperty("java.version"),
                System.getProperty("os.name"),
                System.getProperty("os.version"),
                runtimeMXBean.getUptime(),
                runtime.freeMemory(),
                runtime.totalMemory(),
                runtime.maxMemory()
        );
    }

    @Override
    public Map<String, Object> getSystemStats() {
        Map<String, Object> result = new HashMap<>();

        // 系统基本信息
        result.put("javaVersion", System.getProperty("java.version"));
        result.put("osName", System.getProperty("os.name"));
        result.put("osVersion", System.getProperty("os.version"));

        // 内存信息
        Runtime runtime = Runtime.getRuntime();
        result.put("freeMemory", runtime.freeMemory() / (1024 * 1024));
        result.put("totalMemory", runtime.totalMemory() / (1024 * 1024));
        result.put("maxMemory", runtime.maxMemory() / (1024 * 1024));

        // CPU 核心数
        result.put("availableProcessors", Runtime.getRuntime().availableProcessors());

        return result;
    }

    @Override
    @Transactional
    public boolean refreshCache() {
        configCache.clear();

        List<SystemConfig> allConfigs = systemConfigMapper.selectList(null);
        for (SystemConfig config : allConfigs) {
            configCache.put(config.getConfigKey(), config.getConfigValue());
        }

        return true;
    }
}