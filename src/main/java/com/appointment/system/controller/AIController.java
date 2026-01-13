package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.service.GeminiAIService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {
    
    private final GeminiAIService geminiAIService;
    
    @PostMapping("/suggest-time")
    public ResponseEntity<ApiResponse<Map<String, Object>>> suggestBestTime(
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<String> busyTimes = (List<String>) request.get("busyTimes");
            
            @SuppressWarnings("unchecked")
            Map<String, String> workingHours = (Map<String, String>) request.get("workingHours");
            
            String serviceType = (String) request.get("serviceType");
            Integer duration = (Integer) request.get("duration");
            
            Map<String, Object> suggestion = geminiAIService.suggestBestTime(
                busyTimes, workingHours, serviceType, duration
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("تم اقتراح أفضل الأوقات", suggestion)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في اقتراح الأوقات: " + e.getMessage()));
        }
    }
    
    @PostMapping("/legal-advice")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLegalAdvice(
            @RequestParam String question,
            @RequestParam(required = false) String context) {
        
        try {
            Map<String, Object> advice = geminiAIService.getLegalAdvice(question, context);
            
            return ResponseEntity.ok(
                ApiResponse.success("النصيحة القانونية", advice)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في النصيحة القانونية: " + e.getMessage()));
        }
    }
    
    @PostMapping("/available-slots")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getAvailableSlots(
            @RequestBody Map<String, Object> request) {
        
        try {
            String date = (String) request.get("date");
            Integer duration = (Integer) request.get("duration");
            
            @SuppressWarnings("unchecked")
            List<String> busyTimes = (List<String>) request.get("busyTimes");
            
            List<Map<String, String>> slots = geminiAIService.suggestMultipleTimes(
                date, duration, busyTimes
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("الأوقات المتاحة", slots)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في جلب الأوقات المتاحة"));
        }
    }
    
    @GetMapping("/test")
    public ResponseEntity<ApiResponse<Map<String, String>>> testAI() {
        Map<String, String> response = Map.of(
            "status", "active",
            "service", "Gemini AI Service",
            "message", "✅ خدمة الذكاء الاصطناعي تعمل بشكل طبيعي",
            "features", "اقتراح الأوقات, نصائح قانونية",
            "version", "1.0.0"
        );
        
        return ResponseEntity.ok(
            ApiResponse.success("اختبار Gemini AI", response)
        );
    }
}