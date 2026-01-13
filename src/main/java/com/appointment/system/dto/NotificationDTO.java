package com.appointment.system.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Data;
@Data
 @Builder
    public  class NotificationDTO {
        private Long id;
        private String title;
        private String message;
        private String type;
        private LocalDateTime timestamp;
    }
