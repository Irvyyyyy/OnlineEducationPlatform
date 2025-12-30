package com.example.onlineeducationplatform.controller;

import com.example.onlineeducationplatform.dto.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    @GetMapping("/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.success("pong");
    }

    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> status() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "running");
        data.put("timestamp", new Date());
        data.put("version", "1.0.0");
        data.put("service", "Online Education Platform API");
        return ApiResponse.success(data);
    }

    @GetMapping("/env")
    public ApiResponse<Map<String, String>> environment() {
        Map<String, String> env = new HashMap<>();
        env.put("java.version", System.getProperty("java.version"));
        env.put("os.name", System.getProperty("os.name"));
        env.put("user.dir", System.getProperty("user.dir"));
        return ApiResponse.success(env);
    }
}