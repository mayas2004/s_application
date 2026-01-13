package com.appointment.system.dto.request;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class UpdateAppointmentRequest {
    private String status;
    private String notes;
    public LocalDateTime getAppointmentTime() {
        
        throw new UnsupportedOperationException("Unimplemented method 'getAppointmentTime'");
    }
}