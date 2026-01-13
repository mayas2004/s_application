package com.appointment.system.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class TestController {
    
    @GetMapping("/api/test")
    public Map<String, Object> test() {
        return Map.of(
            "success", true,
            "message", "✅ النظام شغال بنجاح!",
            "status", "running",
            "timestamp", new java.util.Date().toString()
        );
    }
    
    @GetMapping("/ping")
    public String ping() {
        return "pong 🏓";
    }
}