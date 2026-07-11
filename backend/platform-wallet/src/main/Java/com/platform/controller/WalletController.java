package com.platform.controller;

import com.platform.wallet.dto.BalanceResponse;
import com.platform.wallet.dto.RechargeRequest;
import com.platform.wallet.dto.WithdrawRequest;
import com.platform.wallet.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Tag(name = "钱包管理", description = "钱包、余额、交易相关API")
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/create")
    @Operation(summary = "创建钱包")
    public Map<String, Object> createWallet(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "USDT") String currency) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = walletService.createWallet(userId, currency);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "钱包创建成功" : "钱包创建失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/balance")
    @Operation(summary = "查询余额")
    public Map<String, Object> getBalance(
            @RequestParam Long userId,
            @RequestParam(required = false, defaultValue = "USDT") String currency) {
        Map<String, Object> result = new HashMap<>();
        try {
            BalanceResponse response = walletService.getBalance(userId, currency);
            result.put("code", 200);
            result.put("success", true);
            result.put("data", response);
            result.put("message", "查询成功");
        } catch (RuntimeException e) {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/recharge")
    @Operation(summary = "充值")
    public Map<String, Object> recharge(@RequestBody RechargeRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = walletService.recharge(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "充值成功" : "充值失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/withdraw")
    @Operation(summary = "提现")
    public Map<String, Object> withdraw(@RequestBody WithdrawRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = walletService.withdraw(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "提现成功" : "提现失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/transactions")
    @Operation(summary = "获取交易记录")
    public Map<String, Object> getTransactions(
            @RequestParam Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = walletService.getTransactions(userId, type, status);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }
}