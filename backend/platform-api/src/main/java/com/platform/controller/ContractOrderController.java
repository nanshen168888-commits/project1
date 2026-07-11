package com.platform.controller;

import com.platform.contract.dto.OrderRequest;
import com.platform.contract.entity.ContractOrder;
import com.platform.contract.service.ContractOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contract-order")
@RequiredArgsConstructor
@Tag(name = "合约订单", description = "合约交易订单API")
public class ContractOrderController {

    private final ContractOrderService contractOrderService;

    @PostMapping("/open")
    @Operation(summary = "开仓")
    public Map<String, Object> openOrder(@RequestBody OrderRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            ContractOrder order = contractOrderService.openOrder(request);
            result.put("code", 200);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "开仓成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/close/{id}")
    @Operation(summary = "平仓")
    public Map<String, Object> closeOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        try {
            ContractOrder order = contractOrderService.closeOrder(id);
            result.put("code", 200);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "平仓成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list/{userId}")
    @Operation(summary = "获取用户持仓")
    public Map<String, Object> getPositions(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<ContractOrder> orders = contractOrderService.getOpenOrders(userId);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", orders);
        return result;
    }

    @GetMapping("/history/{userId}")
    @Operation(summary = "获取用户历史订单")
    public Map<String, Object> getHistory(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        List<ContractOrder> orders = contractOrderService.getClosedOrders(userId);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", orders);
        return result;
    }
}