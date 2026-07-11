package com.platform.controller;

import com.platform.kyc.dto.KycAuditRequest;
import com.platform.kyc.dto.KycSubmitRequest;
import com.platform.kyc.entity.KycInfo;
import com.platform.kyc.service.KycService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
@Tag(name = "KYC管理", description = "KYC认证相关API")
public class KycController {

    private final KycService kycService;

    @PostMapping("/submit")
    @Operation(summary = "提交KYC申请")
    public Map<String, Object> submit(@RequestBody KycSubmitRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = kycService.submitKyc(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "提交成功，请等待审核" : "提交失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/status/{userId}")
    @Operation(summary = "查询用户KYC状态")
    public Map<String, Object> getStatus(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        KycInfo kycInfo = kycService.getUserKycStatus(userId);
        if (kycInfo != null) {
            result.put("code", 200);
            result.put("success", true);
            result.put("data", kycInfo);
            result.put("message", "查询成功");
        } else {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", "未找到KYC记录");
        }
        return result;
    }

    @GetMapping("/pending")
    @Operation(summary = "获取待审核列表")
    public Map<String, Object> getPendingList() {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = kycService.getPendingList();
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取KYC列表")
    public Map<String, Object> getList(
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = kycService.getKycList(status);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }

    @PostMapping("/audit")
    @Operation(summary = "审核KYC")
    public Map<String, Object> audit(@RequestBody KycAuditRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = kycService.auditKyc(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "审核成功" : "审核失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}