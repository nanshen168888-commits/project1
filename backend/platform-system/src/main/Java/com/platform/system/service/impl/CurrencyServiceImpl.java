package com.platform.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.platform.system.entity.CurrencyConfig;
import com.platform.system.mapper.CurrencyMapper;
import com.platform.system.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl extends ServiceImpl<CurrencyMapper, CurrencyConfig> implements CurrencyService {

    private final CurrencyMapper currencyMapper;

    @Override
    public List<CurrencyConfig> list() {
        LambdaQueryWrapper<CurrencyConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(CurrencyConfig::getSortOrder);
        return currencyMapper.selectList(wrapper);
    }

    @Override
    public CurrencyConfig toggleStatus(String symbol) {
        LambdaQueryWrapper<CurrencyConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CurrencyConfig::getSymbol, symbol);
        CurrencyConfig config = currencyMapper.selectOne(wrapper);

        if (config == null) {
            throw new RuntimeException("币种不存在: " + symbol);
        }

        if ("active".equals(config.getStatus())) {
            config.setStatus("paused");
        } else {
            config.setStatus("active");
        }

        currencyMapper.updateById(config);
        log.info("币种 {} 状态切换为: {}", symbol, config.getStatus());
        return config;
    }

    @Override
    public void updatePrice(String symbol, double changePercent, int duration) {
        LambdaQueryWrapper<CurrencyConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CurrencyConfig::getSymbol, symbol);
        CurrencyConfig config = currencyMapper.selectOne(wrapper);

        if (config == null) {
            throw new RuntimeException("币种不存在: " + symbol);
        }

        // 模拟价格变化
        BigDecimal currentPrice = config.getPrice();
        double change = changePercent / 100;
        BigDecimal newPrice = currentPrice.multiply(BigDecimal.valueOf(1 + change));

        config.setPrice(newPrice);
        config.setChange24h(BigDecimal.valueOf(changePercent));
        currencyMapper.updateById(config);

        log.info("币种 {} 价格更新: {} -> {}, 涨跌: {}%, 持续: {}分钟",
                symbol, currentPrice, newPrice, changePercent, duration);
    }
}