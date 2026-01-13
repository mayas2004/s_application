package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.dto.response.AppointmentResponse;
import com.appointment.system.service.AppointmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/lawyer")
@RequiredArgsConstructor
public class LawyerController {
    
    private final AppointmentService appointmentService;
    
    @GetMapping("/appointments")
    @PreAuthorize("hasRole('محامي')")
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
    @PreAuthorize("hasRole('محامي')")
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
    

    @GetMapping("/appointments/status/{status}")
    @PreAuthorize("hasRole('محامي')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointmentsByStatus(
            @org.springframework.web.bind.annotation.PathVariable String status) {
        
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

    @GetMapping("/appointments/today")
    @PreAuthorize("hasRole('محامي')")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getTodayAppointments() {
        try {
            List<AppointmentResponse> allAppointments = appointmentService.getAllAppointments();
            
            List<AppointmentResponse> todayAppointments = allAppointments.stream()
                .filter(a -> {
                    java.time.LocalDate appointmentDate = a.getAppointmentTime().toLocalDate();
                    java.time.LocalDate today = java.time.LocalDate.now();
                    return appointmentDate.equals(today);
                })
                .toList();
            
            return ResponseEntity.ok(
                ApiResponse.success("مواعيد اليوم", todayAppointments)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/stats")
    @PreAuthorize("hasRole('محامي')")
    public ResponseEntity<ApiResponse<?>> getLawyerStats() {
        try {
            List<AppointmentResponse> allAppointments = appointmentService.getAllAppointments();
            
            long total = allAppointments.size();
            long today = allAppointments.stream()
                .filter(a -> a.getAppointmentTime().toLocalDate().equals(java.time.LocalDate.now()))
                .count();
            long upcoming = allAppointments.stream()
                .filter(a -> a.getAppointmentTime().isAfter(java.time.LocalDateTime.now()))
                .count();
            
            return ResponseEntity.ok(
                ApiResponse.success("إحصائيات المحامي", new Object() {
                    public long totalAppointments = total;
                    public long todayAppointments = today;
                    public long upcomingAppointments = upcoming;
                })
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}