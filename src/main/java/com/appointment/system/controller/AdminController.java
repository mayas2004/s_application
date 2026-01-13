package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.dto.response.AppointmentResponse;
import com.appointment.system.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final AppointmentService appointmentService;
    
    @GetMapping("/appointments")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAllAppointments() {
        try {
            List<AppointmentResponse> appointments = appointmentService.getAllAppointments();
            return ResponseEntity.ok(
                ApiResponse.success("جميع المواعيد", appointments)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/appointments/pending")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getPendingAppointments() {
        try {
            List<AppointmentResponse> appointments = appointmentService.getPendingAppointments();
            return ResponseEntity.ok(
                ApiResponse.success("المواعيد المعلقة", appointments)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/appointments/{appointmentId}/approve")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> approveAppointment(
            @PathVariable Long appointmentId,
            @RequestParam(required = false) String comments) {
        
        try {
            AppointmentResponse appointment = appointmentService.approveAppointment(appointmentId, comments);
            return ResponseEntity.ok(
                ApiResponse.success("تمت الموافقة على الموعد", appointment)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/appointments/{appointmentId}/reject")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<AppointmentResponse>> rejectAppointment(
            @PathVariable Long appointmentId,
            @RequestParam String reason) {
        
        try {
            AppointmentResponse appointment = appointmentService.rejectAppointment(appointmentId, reason);
            return ResponseEntity.ok(
                ApiResponse.success("تم رفض الموعد", appointment)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/appointments/status/{status}")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointmentsByStatus(
            @PathVariable String status) {
        
        try {
            List<AppointmentResponse> appointments = appointmentService.getAppointmentsByStatus(status);
            return ResponseEntity.ok(
                ApiResponse.success("المواعيد بحالة: " + status, appointments)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<?>> getStats() {
        try {
            List<AppointmentResponse> allAppointments = appointmentService.getAllAppointments();
            
            long total = allAppointments.size();
            long pending = allAppointments.stream()
                .filter(a -> "PENDING".equals(a.getStatus()))
                .count();
            long confirmed = allAppointments.stream()
                .filter(a -> "CONFIRMED".equals(a.getStatus()))
                .count();
            long completed = allAppointments.stream()
                .filter(a -> "COMPLETED".equals(a.getStatus()))
                .count();
            long cancelled = allAppointments.stream()
                .filter(a -> "CANCELLED".equals(a.getStatus()))
                .count();
            long rejected = allAppointments.stream()
                .filter(a -> "REJECTED".equals(a.getStatus()))
                .count();
            
            return ResponseEntity.ok(
                ApiResponse.success("إحصائيات النظام", new Object() {
                    public long totalAppointments = total;
                    public long pendingAppointments = pending;
                    public long confirmedAppointments = confirmed;
                    public long completedAppointments = completed;
                    public long cancelledAppointments = cancelled;
                    public long rejectedAppointments = rejected;
                })
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/appointments/search")
    @PreAuthorize("hasRole('مدير')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> searchAppointments(
            @RequestParam(required = false) String clientName,
            @RequestParam(required = false) String status) {
        
        try {
            List<AppointmentResponse> allAppointments = appointmentService.getAllAppointments();
            
            List<AppointmentResponse> filteredAppointments = allAppointments.stream()
                .filter(a -> {
                    boolean matchesName = true;
                    boolean matchesStatus = true;
                    
                    if (clientName != null && !clientName.trim().isEmpty()) {
                        matchesName = a.getClientName() != null && 
                            a.getClientName().toLowerCase().contains(clientName.toLowerCase());
                    }
                    
                    if (status != null && !status.trim().isEmpty()) {
                        matchesStatus = status.equals(a.getStatus());
                    }
                    
                    return matchesName && matchesStatus;
                })
                .toList();
            
            return ResponseEntity.ok(
                ApiResponse.success("نتائج البحث", filteredAppointments)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}