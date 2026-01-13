package com.appointment.system.controller;

import com.appointment.system.dto.request.UpdateAppointmentRequest;
import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.dto.response.AppointmentResponse;
import com.appointment.system.service.AppointmentService;
import com.appointment.system.entity.User;
import com.appointment.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {
    
    private final AppointmentService appointmentService;
    private final UserRepository userRepository;
    
    @PostMapping("/book")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @RequestBody com.appointment.system.dto.request.AppointmentRequest request) {
        try {
            Long clientId = getCurrentUserId();
            AppointmentResponse response = appointmentService.bookAppointment(request, clientId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم حجز الموعد بنجاح", response)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/my-appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments() {
        try {
            Long clientId = getCurrentUserId();
            List<AppointmentResponse> responses = appointmentService.getClientAppointments(clientId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم جلب المواعيد بنجاح", responses)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}/time")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointmentTime(
            @PathVariable Long appointmentId,
            @RequestBody Map<String, String> request) {
        try {
            Long clientId = getCurrentUserId();
            String newTimeStr = request.get("appointmentTime");
            
            if (newTimeStr == null || newTimeStr.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ApiResponse.error("يجب إدخال الوقت الجديد"));
            }
            
            LocalDateTime newTime = LocalDateTime.parse(newTimeStr);
            AppointmentResponse response = appointmentService.updateAppointmentTime(appointmentId, newTime, clientId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم تعديل وقت الموعد بنجاح", response)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PutMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> updateAppointment(
            @PathVariable Long appointmentId,
            @RequestBody UpdateAppointmentRequest request) {
        try {
            Long clientId = getCurrentUserId();
            AppointmentResponse response = appointmentService.updateAppointment(appointmentId, request, clientId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم تعديل الموعد بنجاح", response)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/{appointmentId}/cancel")
    public ResponseEntity<ApiResponse<AppointmentResponse>> cancelAppointment(
            @PathVariable Long appointmentId) {
        try {
            Long clientId = getCurrentUserId();
            AppointmentResponse response = appointmentService.cancelAppointment(appointmentId, clientId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إلغاء الموعد بنجاح", response)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/{appointmentId}")
    public ResponseEntity<ApiResponse<AppointmentResponse>> getAppointment(
            @PathVariable Long appointmentId) {
        try {
            AppointmentResponse response = appointmentService.getAppointmentById(appointmentId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم جلب الموعد", response)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            return userRepository.findByUsername(username)
                .map(User::getId)
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));
        }
        throw new RuntimeException("يجب تسجيل الدخول أولاً");
    }
}