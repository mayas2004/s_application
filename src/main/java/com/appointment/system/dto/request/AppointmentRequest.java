package com.appointment.system.dto.request;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AppointmentRequest {
    private Long serviceId;
    private LocalDateTime appointmentTime;
    private String notes;
}