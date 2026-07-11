package com.platform.controller;

import com.platform.system.entity.CurrencyConfig;
import com.platform.system.service.CurrencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/currency")
@RequiredArgsConstructor
@Tag(name = "币种管理", description = "币种状态管理API")
public class CurrencyController {

    private final CurrencyService currencyService;

    @GetMapping("/list")
    @Operation(summary = "获取所有币种")
    public Map<String, Object> list() {
        Map<String, Object> result = new HashMap<>();
        List<CurrencyConfig> list = currencyService.list();
        result.put("code", 200);
        result.put("success", true);
        result.put("data", list);
        return result;
    }

    @PostMapping("/toggle/{symbol}")
    @Operation(summary = "切换币种状态")
    public Map<String, Object> toggleStatus(@PathVariable String symbol) {
        Map<String, Object> result = new HashMap<>();
        try {
            CurrencyConfig config = currencyService.toggleStatus(symbol);
            result.put("code", 200);
            result.put("success", true);
            result.put("data", config);
            result.put("message", "状态切换成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/update-price")
    @Operation(summary = "更新币种价格/涨跌")
    public Map<String, Object> updatePrice(@RequestBody Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        try {
            String symbol = (String) params.get("symbol");
            double changePercent = Double.parseDouble(params.get("changePercent").toString());
            int duration = Integer.parseInt(params.get("duration").toString());
            currencyService.updatePrice(symbol, changePercent, duration);
            result.put("code", 200);
            result.put("success", true);
            result.put("message", "价格更新成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}