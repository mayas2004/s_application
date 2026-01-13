package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/email-test")
@RequiredArgsConstructor
public class EmailTestController {
    
    private final EmailService emailService;
    
    @PostMapping("/send-test")
    public ResponseEntity<ApiResponse<String>> sendTestEmail(@RequestBody Map<String, String> request) {
        try {
            String toEmail = request.get("email");
            
            if (toEmail == null || toEmail.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("الإيميل مطلوب"));
            }
            
            emailService.sendTestEmail(toEmail);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال إيميل اختبار إلى: " + toEmail, null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ: " + e.getMessage()));
        }
    }
    
    @PostMapping("/send-confirmation")
    public ResponseEntity<ApiResponse<String>> sendConfirmationEmail(@RequestBody Map<String, String> request) {
        try {
            String toEmail = request.get("email");
            String name = request.get("name");
            
            if (toEmail == null || toEmail.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("الإيميل مطلوب"));
            }
            
            emailService.sendAppointmentConfirmation(
                toEmail,
                name != null ? name : "عميل تجريبي",
                "2026-01-15 10:30:00",
                "استشارة قانونية اختبارية",
                "TEST-1001"
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال إيميل تأكيد إلى: " + toEmail, null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ: " + e.getMessage()));
        }
    }
    
    @PostMapping("/send-approval")
    public ResponseEntity<ApiResponse<String>> sendApprovalEmail(@RequestBody Map<String, String> request) {
        try {
            String toEmail = request.get("email");
            String name = request.get("name");
            
            if (toEmail == null || toEmail.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("الإيميل مطلوب"));
            }
            
            emailService.sendFinalApprovalEmail(
                toEmail,
                name != null ? name : "عميل تجريبي",
                "APT-2026-001",
                "2026-01-15 10:30:00",
                "استشارة قانونية أولية",
                "المحامي أحمد محمد"
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال إيميل موافقة إلى: " + toEmail, null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ: " + e.getMessage()));
        }
    }
    
    @PostMapping("/send-rejection")
    public ResponseEntity<ApiResponse<String>> sendRejectionEmail(@RequestBody Map<String, String> request) {
        try {
            String toEmail = request.get("email");
            String name = request.get("name");
            String reason = request.get("reason");
            if (toEmail == null || toEmail.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("الإيميل مطلوب"));
            }
            
            emailService.sendRejectionEmail(
                toEmail,
                name != null ? name : "عميل تجريبي",
                "APT-2026-002",
                reason != null ? reason : "الوقت غير متاح"
            );
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال إيميل الرفض إلى: " + toEmail, null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ: " + e.getMessage()));
        }
    }
}