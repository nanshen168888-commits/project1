package com.platform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class LoginController {

    @GetMapping("/login")
    public Map<String, Object> login() {

        return Map.of(
                "code", 200,
                "success", true,
                "message", "Login API"
        );
    }
}