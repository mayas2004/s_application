package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.entity.WorkSchedule;
import com.appointment.system.service.WorkScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class WorkScheduleController {
    
    private final WorkScheduleService workScheduleService;
    
    @GetMapping("/check-availability")
    public ResponseEntity<ApiResponse<Boolean>> checkAvailability(
            @RequestParam String dayOfWeek,
            @RequestParam String time,
            @RequestParam(required = false) Long lawyerId) {
        
        try {
            LocalTime checkTime = LocalTime.parse(time);
            boolean isAvailable = workScheduleService.isTimeAvailable(dayOfWeek, checkTime, lawyerId);
            
            return ResponseEntity.ok(
                ApiResponse.success(
                    isAvailable ? "الوقت متاح" : "الوقت غير متاح",
                    isAvailable
                )
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/working-hours")
    public ResponseEntity<ApiResponse<String>> getWorkingHours(
            @RequestParam String dayOfWeek,
            @RequestParam(required = false) Long lawyerId) {
        
        try {
            String hours = workScheduleService.getWorkingHours(dayOfWeek, lawyerId);
            return ResponseEntity.ok(ApiResponse.success("ساعات العمل", hours));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<WorkSchedule>>> getAllSchedules() {
        try {
            List<WorkSchedule> schedules = workScheduleService.getAllSchedules();
            return ResponseEntity.ok(ApiResponse.success("جميع جداول العمل", schedules));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<WorkSchedule>> addSchedule(@RequestBody WorkSchedule schedule) {
        try {
            WorkSchedule savedSchedule = workScheduleService.addSchedule(schedule);
            return ResponseEntity.ok(ApiResponse.success("تم إضافة الجدول", savedSchedule));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}