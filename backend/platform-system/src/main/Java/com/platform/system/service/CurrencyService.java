package com.platform.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.platform.system.entity.CurrencyConfig;

import java.util.List;

public interface CurrencyService extends IService<CurrencyConfig> {

    /**
     * 获取所有币种
     */
    List<CurrencyConfig> list();

    /**
     * 切换币种交易状态
     */
    CurrencyConfig toggleStatus(String symbol);

    /**
     * 更新币种价格（涨跌模拟）
     */
    void updatePrice(String symbol, double changePercent, int duration);
}