package com.platform.controller;

import com.platform.payment.dto.PaymentRequest;
import com.platform.payment.dto.PaymentResponse;
import com.platform.payment.entity.PaymentOrder;
import com.platform.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Tag(name = "支付管理", description = "支付相关API")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    @Operation(summary = "创建支付订单")
    public Map<String, Object> createPayment(@RequestBody PaymentRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            PaymentResponse response = paymentService.createPayment(request);
            result.put("code", 200);
            result.put("success", true);
            result.put("data", response);
            result.put("message", "订单创建成功");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/status/{orderNo}")
    @Operation(summary = "查询支付状态")
    public Map<String, Object> getStatus(
            @Parameter(description = "订单编号", required = true, example = "PAY202607091430001")
            @PathVariable String orderNo) {
        Map<String, Object> result = new HashMap<>();
        PaymentOrder order = paymentService.getPaymentStatus(orderNo);
        if (order != null) {
            result.put("code", 200);
            result.put("success", true);
            result.put("data", order);
            result.put("message", "查询成功");
        } else {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", "订单不存在");
        }
        return result;
    }

    @PostMapping("/callback")
    @Operation(summary = "支付回调接口")
    public Map<String, Object> callback(
            @RequestParam String orderNo,
            @RequestParam String transactionId,
            @RequestParam String status,
            @RequestParam(required = false) String data,
            @RequestParam(required = false) String ip) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = paymentService.handleCallback(orderNo, transactionId, status, data, ip);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "回调处理成功" : "回调处理失败");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/cancel/{orderNo}")
    @Operation(summary = "取消支付")
    public Map<String, Object> cancel(
            @Parameter(description = "订单编号", required = true, example = "PAY202607091430001")
            @PathVariable String orderNo) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = paymentService.cancelPayment(orderNo);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "取消成功" : "取消失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户支付记录")
    public Map<String, Object> getUserPayments(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = paymentService.getUserPayments(userId, status);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }
}