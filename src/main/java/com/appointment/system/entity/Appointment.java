package com.appointment.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "appointments")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor

public class Appointment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private User client;
    
    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private LegalService service;
    
    private LocalDateTime appointmentTime;
    private Integer duration; 
    
    private String status; // PENDING, CONFIRMED, CANCELLED, COMPLETED, REJECTED
    private String notes;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
}