package com.platform.controller;

import com.platform.system.dto.SendEmailRequest;
import com.platform.system.dto.SendMessageRequest;
import com.platform.system.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
@Tag(name = "消息通知", description = "站内消息、邮件通知相关API")
public class MessageController {

    private final MessageService messageService;

    @PostMapping("/send")
    @Operation(summary = "发送站内消息")
    public Map<String, Object> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = messageService.sendMessage(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "消息发送成功" : "消息发送失败");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PostMapping("/email")
    @Operation(summary = "发送邮件")
    public Map<String, Object> sendEmail(@Valid @RequestBody SendEmailRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = messageService.sendEmail(request);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "邮件发送成功" : "邮件发送失败");
        } catch (Exception e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @GetMapping("/list")
    @Operation(summary = "获取消息列表")
    public Map<String, Object> getMessages(
            @RequestParam Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> data = messageService.getUserMessages(userId, status, page, size);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", data);
        result.put("message", "查询成功");
        return result;
    }

    @PutMapping("/read/{id}")
    @Operation(summary = "标记消息为已读")
    public Map<String, Object> markAsRead(
            @Parameter(description = "消息ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = messageService.markAsRead(id, userId);
            result.put("code", success ? 200 : 500);
            result.put("success", success);
            result.put("message", success ? "已标记为已读" : "操作失败");
        } catch (RuntimeException e) {
            result.put("code", 400);
            result.put("success", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    @PutMapping("/read/all")
    @Operation(summary = "标记所有消息为已读")
    public Map<String, Object> markAllAsRead(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        boolean success = messageService.markAllAsRead(userId);
        result.put("code", success ? 200 : 500);
        result.put("success", success);
        result.put("message", success ? "已全部标记为已读" : "操作失败");
        return result;
    }

    @GetMapping("/unread/count")
    @Operation(summary = "获取未读消息数量")
    public Map<String, Object> getUnreadCount(@RequestParam Long userId) {
        Map<String, Object> result = new HashMap<>();
        int count = messageService.getUnreadCount(userId);
        result.put("code", 200);
        result.put("success", true);
        result.put("data", count);
        result.put("message", "查询成功");
        return result;
    }
}