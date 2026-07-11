package com.platform.controller;

import com.platform.contract.dto.ContractCreateRequest;
import com.platform.contract.dto.ContractSignRequest;
import com.platform.contract.dto.ContractUpdateRequest;
import com.platform.contract.entity.Contract;
import com.platform.contract.service.ContractService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/contract")
@RequiredArgsConstructor
@Tag(name = "合约管理", description = "合约相关API")
public class ContractController {

    private final ContractService contractService;

    @PostMapping
    @Operation(summary = "创建合约")
    public Map<String, Object> create(@RequestBody ContractCreateRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = contractService.createContract(request);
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

    @GetMapping("/{id}")
    @Operation(summary = "获取合约详情")
    public Map<String, Object> getById(
            @Parameter(description = "合约ID", required = true, example = "1")
            @PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        Contract contract = contractService.getContractDetail(id);
        if (contract != null) {
            result.put("code", 200);
            result.put("success", true);
            result.put("data", contract);
            result.put("message", "查询成功");
        } else {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", "合约不存在");
        }
        return result;
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户相关合约列表")
    public Map<String, Object> getUserContracts(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long userId,
            @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        // 直接调用，不用中间变量
        result.put("code", 200);
        result.put("success", true);
        result.put("data", contractService.getUserContracts(userId, status));
        result.put("message", "查询成功");
        return result;
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新合约")
    public Map<String, Object> update(
            @Parameter(description = "合约ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody ContractUpdateRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = contractService.updateContract(id, request);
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

    @PostMapping("/sign")
    @Operation(summary = "签署合约")
    public Map<String, Object> sign(@RequestBody ContractSignRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = contractService.signContract(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "签署成功" : "签署失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "取消合约")
    public Map<String, Object> cancel(
            @Parameter(description = "合约ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestParam(required = false) String remark) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = contractService.cancelContract(id, remark);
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
}