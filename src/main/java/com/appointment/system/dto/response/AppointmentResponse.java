package com.appointment.system.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
// AppointmentResponse.java
@Data
@Builder
public class AppointmentResponse {
    private Long id;
    private String clientName;
    private String clientEmail;
    private String serviceName;
    private LocalDateTime appointmentTime;
    private Integer duration;
    private String status;
    private Double price;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}