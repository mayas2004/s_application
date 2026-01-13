package com.appointment.system.repository;

import com.appointment.system.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByClientId(Long clientId);
    
    List<Appointment> findByStatus(String status);
    
    List<Appointment> findByClientIdAndStatus(Long clientId, String status);
    
    List<Appointment> findByAppointmentTimeBetweenAndStatusNot(
        LocalDateTime startTime, 
        LocalDateTime endTime, 
        String status
    );
    
    List<Appointment> findByAppointmentTimeBetween(
        LocalDateTime startOfDay,
        LocalDateTime endOfDay
    );
    
    List<Appointment> findByServiceId(Long serviceId);
    
    List<Appointment> findByClientIdAndAppointmentTimeBetween(
        Long clientId,
        LocalDateTime start,
        LocalDateTime end
    );
    
    Optional<Appointment> findTopByClientIdOrderByAppointmentTimeDesc(Long clientId);
    
    List<Appointment> findByAppointmentTimeAfterAndStatusNot(
        LocalDateTime dateTime,
        String status
    );
    
    long countByStatus(String status);
    
    long countByClientId(Long clientId);
    
    boolean existsByClientIdAndAppointmentTime(Long clientId, LocalDateTime appointmentTime);
}