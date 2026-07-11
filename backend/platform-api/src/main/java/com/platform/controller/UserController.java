package com.platform.controller;

import com.platform.user.entity.User;
import com.platform.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户相关API")
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    @Operation(summary = "获取用户列表")
    public Map<String, Object> list() {
        java.util.List<User> users = userService.getListWithCache();  // 使用带缓存的方法
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("success", true);
        result.put("data", users);
        result.put("count", users.size());
        return result;
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户")
    public Map<String, Object> getById(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long id) {
        User user = userService.getUserById(id);  // 使用带缓存的方法
        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            result.put("success", true);
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("success", false);
            result.put("message", "用户不存在");
        }
        return result;
    }

    @PostMapping
    @Operation(summary = "创建用户")
    public Map<String, Object> create(@RequestBody User user) {
        boolean saved = userService.save(user);
        Map<String, Object> result = new HashMap<>();
        result.put("code", saved ? 200 : 500);
        result.put("success", saved);
        result.put("message", saved ? "创建成功" : "创建失败");
        if (saved) {
            result.put("data", user);
        }
        return result;
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户")
    public Map<String, Object> update(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long id,
            @RequestBody User user) {
        user.setId(id);
        boolean updated = userService.updateUserById(user);  // 使用带缓存的方法
        Map<String, Object> result = new HashMap<>();
        result.put("code", updated ? 200 : 500);
        result.put("success", updated);
        result.put("message", updated ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户")
    public Map<String, Object> delete(
            @Parameter(description = "用户ID", required = true, example = "1")
            @PathVariable Long id) {
        boolean deleted = userService.deleteUserById(id);  // 使用带缓存的方法
        Map<String, Object> result = new HashMap<>();
        result.put("code", deleted ? 200 : 500);
        result.put("success", deleted);
        result.put("message", deleted ? "删除成功" : "删除失败");
        return result;
    }
}