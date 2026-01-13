package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.dto.response.ServiceResponse;
import com.appointment.system.service.LegalServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@RequiredArgsConstructor
public class LegalServiceController {
    
    private final LegalServiceService legalServiceService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<ServiceResponse>>> getAllServices() {
        try {
            List<ServiceResponse> services = legalServiceService.getAllServices();
            
            return ResponseEntity.ok(
                ApiResponse.success("تم جلب الخدمات بنجاح", services)
            );
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}