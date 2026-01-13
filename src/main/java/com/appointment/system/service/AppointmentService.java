package com.appointment.system.service;

import com.appointment.system.dto.request.AppointmentRequest;
import com.appointment.system.dto.request.UpdateAppointmentRequest;
import com.appointment.system.dto.response.AppointmentResponse;
import com.appointment.system.entity.Appointment;
import com.appointment.system.entity.LegalService;
import com.appointment.system.entity.User;
import com.appointment.system.repository.AppointmentRepository;
import com.appointment.system.repository.LegalServiceRepository;
import com.appointment.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {
    
    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final LegalServiceRepository legalServiceRepository;
    private final EmailService emailService;
    private final WorkScheduleService workScheduleService;
    
    public AppointmentResponse bookAppointment(AppointmentRequest request, Long clientId) {
        User client = userRepository.findById(clientId)
            .orElseThrow(() -> new RuntimeException("العميل غير موجود"));
        
        LegalService service = legalServiceRepository.findById(request.getServiceId())
            .orElseThrow(() -> new RuntimeException("الخدمة غير موجودة"));
        
        if (request.getAppointmentTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("لا يمكن حجز موعد في الماضي");
        }
        
        LocalDateTime endTime = request.getAppointmentTime().plusMinutes(service.getDuration());
        List<Appointment> conflictingAppointments = appointmentRepository
            .findByAppointmentTimeBetweenAndStatusNot(
                request.getAppointmentTime(), 
                endTime, 
                "CANCELLED"
            );
        
        boolean hasConflict = !conflictingAppointments.isEmpty();
        
        if (hasConflict) {
            throw new RuntimeException("هناك موعد آخر في هذا الوقت");
        }
        
        if (!isWithinWorkingHours(request.getAppointmentTime(), service.getDuration())) {
            throw new RuntimeException("الوقت خارج ساعات العمل");
        }
        
        Appointment appointment = Appointment.builder()
            .client(client)
            .service(service)
            .appointmentTime(request.getAppointmentTime())
            .duration(service.getDuration())
            .status("PENDING")
            .notes(request.getNotes())
            .createdAt(LocalDateTime.now())
            .updatedAt(LocalDateTime.now())
            .build();
        
        Appointment savedAppointment = appointmentRepository.save(appointment);
        
        sendConfirmationEmail(savedAppointment);
        
        return convertToResponse(savedAppointment);
    }
    
    public AppointmentResponse updateAppointmentTime(Long appointmentId, LocalDateTime newTime, Long clientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        
        if (!appointment.getClient().getId().equals(clientId)) {
            throw new RuntimeException("لا يمكنك تعديل موعد ليس لك");
        }
        
        if (!"PENDING".equals(appointment.getStatus())) {
            throw new RuntimeException("لا يمكن تعديل موعد تمت الموافقة عليه");
        }
        
        if (newTime.isBefore(LocalDateTime.now())) {
            throw new RuntimeException("لا يمكن تعديل موعد إلى وقت في الماضي");
        }
        
        if (!isWithinWorkingHours(newTime, appointment.getDuration())) {
            throw new RuntimeException("الوقت الجديد خارج ساعات العمل");
        }
        
        LocalDateTime endTime = newTime.plusMinutes(appointment.getDuration());
        List<Appointment> conflictingAppointments = appointmentRepository
            .findByAppointmentTimeBetweenAndStatusNot(
                newTime, 
                endTime, 
                "CANCELLED"
            );
        
        conflictingAppointments = conflictingAppointments.stream()
            .filter(a -> !a.getId().equals(appointmentId))
            .collect(Collectors.toList());
        
        boolean hasConflict = !conflictingAppointments.isEmpty();
        
        if (hasConflict) {
            throw new RuntimeException("هناك موعد آخر في هذا الوقت");
        }
        
        LocalDateTime oldTime = appointment.getAppointmentTime();
        
        appointment.setAppointmentTime(newTime);
        appointment.setUpdatedAt(LocalDateTime.now());
        
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        sendTimeUpdateEmail(appointment, oldTime, newTime);
        
        return convertToResponse(updatedAppointment);
    }
    
    public AppointmentResponse updateAppointment(Long appointmentId, UpdateAppointmentRequest request, Long clientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        
        if (!appointment.getClient().getId().equals(clientId)) {
            throw new RuntimeException("لا يمكنك تعديل موعد ليس لك");
        }
        
        if (!"PENDING".equals(appointment.getStatus())) {
            throw new RuntimeException("لا يمكن تعديل موعد تمت الموافقة عليه");
        }
        
        boolean changed = false;
        LocalDateTime oldTime = null;
        LocalDateTime newTime = null;
        
        if (request.getAppointmentTime() != null) {
            if (request.getAppointmentTime().isBefore(LocalDateTime.now())) {
                throw new RuntimeException("لا يمكن تعديل موعد إلى وقت في الماضي");
            }
            
            if (!isWithinWorkingHours(request.getAppointmentTime(), appointment.getDuration())) {
                throw new RuntimeException("الوقت الجديد خارج ساعات العمل");
            }
            
            LocalDateTime endTime = request.getAppointmentTime().plusMinutes(appointment.getDuration());
            List<Appointment> conflictingAppointments = appointmentRepository
                .findByAppointmentTimeBetweenAndStatusNot(
                    request.getAppointmentTime(), 
                    endTime, 
                    "CANCELLED"
                );
            
            conflictingAppointments = conflictingAppointments.stream()
                .filter(a -> !a.getId().equals(appointmentId))
                .collect(Collectors.toList());
            
            boolean hasConflict = !conflictingAppointments.isEmpty();
            
            if (hasConflict) {
                throw new RuntimeException("هناك موعد آخر في هذا الوقت");
            }
            
            oldTime = appointment.getAppointmentTime();
            newTime = request.getAppointmentTime();
            appointment.setAppointmentTime(newTime);
            changed = true;
        }
        
        if (request.getNotes() != null && !request.getNotes().trim().isEmpty()) {
            appointment.setNotes(request.getNotes());
            changed = true;
        }
        
        if (request.getStatus() != null && "CANCELLED".equals(request.getStatus())) {
            throw new RuntimeException("لإلغاء الموعد، استخدم نقطة الإلغاء المخصصة");
        }
        
        if (!changed) {
            throw new RuntimeException("لم تقم بأي تعديل");
        }
        
        appointment.setUpdatedAt(LocalDateTime.now());
        Appointment updatedAppointment = appointmentRepository.save(appointment);
        
        if (oldTime != null && newTime != null) {
            sendTimeUpdateEmail(appointment, oldTime, newTime);
        }
        
        return convertToResponse(updatedAppointment);
    }
    
    public AppointmentResponse cancelAppointment(Long appointmentId, Long clientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        
        if (!appointment.getClient().getId().equals(clientId)) {
            throw new RuntimeException("لا يمكنك إلغاء موعد ليس لك");
        }
        
        String status = appointment.getStatus();
        LocalDateTime now = LocalDateTime.now();
        
        if (status.equals("PENDING")) {
        } 
        else if (status.equals("CONFIRMED")) {
            if (now.plusHours(48).isAfter(appointment.getAppointmentTime())) {
                throw new RuntimeException("لا يمكن الإلغاء قبل أقل من 48 ساعة من الموعد المؤكد");
            }
        }
        else if (status.equals("CANCELLED")) {
            throw new RuntimeException("الموعد ملغى بالفعل");
        }
        else {
            throw new RuntimeException("لا يمكن الإلغاء في هذه الحالة");
        }
        
        appointment.setStatus("CANCELLED");
        appointment.setUpdatedAt(LocalDateTime.now());
        
        Appointment cancelledAppointment = appointmentRepository.save(appointment);
        
        sendCancellationEmail(appointment);
        
        return convertToResponse(cancelledAppointment);
    }
    
    public AppointmentResponse approveAppointment(Long appointmentId, String comments) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        
        if (!appointment.getStatus().equals("PENDING")) {
            throw new RuntimeException("لا يمكن الموافقة إلا على موعد معلق");
        }
        
        appointment.setStatus("CONFIRMED");
        appointment.setUpdatedAt(LocalDateTime.now());
        
        if (comments != null && !comments.trim().isEmpty()) {
            String currentNotes = appointment.getNotes() != null ? 
                appointment.getNotes() + "\n" : "";
            appointment.setNotes(currentNotes + "تعليق الإدارة: " + comments);
        }
        
        Appointment approvedAppointment = appointmentRepository.save(appointment);
        
        sendApprovalEmail(appointment);
        
        return convertToResponse(approvedAppointment);
    }
    
   
    public AppointmentResponse rejectAppointment(Long appointmentId, String reason) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        
        if (!appointment.getStatus().equals("PENDING")) {
            throw new RuntimeException("لا يمكن رفض إلا موعد معلق");
        }
        
        appointment.setStatus("REJECTED");
        appointment.setUpdatedAt(LocalDateTime.now());
        
        if (reason != null && !reason.trim().isEmpty()) {
            String currentNotes = appointment.getNotes() != null ? 
                appointment.getNotes() + "\n" : "";
            appointment.setNotes(currentNotes + "سبب الرفض: " + reason);
        } else {
            throw new RuntimeException("يجب إدخال سبب الرفض");
        }
        
        Appointment rejectedAppointment = appointmentRepository.save(appointment);
        
        sendRejectionEmail(appointment, reason);
        
        return convertToResponse(rejectedAppointment);
    }
    
  
    private boolean isWithinWorkingHours(LocalDateTime appointmentTime, int duration) {
        String dayOfWeek = appointmentTime.getDayOfWeek().toString();
        LocalTime time = appointmentTime.toLocalTime();
        LocalTime endTime = time.plusMinutes(duration);
        
        boolean startOk = workScheduleService.isTimeAvailable(dayOfWeek, time, null);
        
        boolean endOk = workScheduleService.isTimeAvailable(dayOfWeek, endTime, null);
        
        return startOk && endOk;
    }
    
    private void sendConfirmationEmail(Appointment appointment) {
        try {
            emailService.sendAppointmentConfirmation(
                appointment.getClient().getEmail(),
                appointment.getClient().getUsername(),
                appointment.getAppointmentTime().toString(),
                appointment.getService().getName(),
                appointment.getId().toString()
            );
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إيميل التأكيد: " + e.getMessage());
        }
    }
    
    private void sendTimeUpdateEmail(Appointment appointment, LocalDateTime oldTime, LocalDateTime newTime) {
        try {
            emailService.sendAppointmentUpdate(
                appointment.getClient().getEmail(),
                appointment.getClient().getUsername(),
                appointment.getId().toString(),
                oldTime.toString(),
                newTime.toString()
            );
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إيميل التعديل: " + e.getMessage());
        }
    }
    
    private void sendCancellationEmail(Appointment appointment) {
        try {
            emailService.sendCancellationEmail(
                appointment.getClient().getEmail(),
                appointment.getClient().getUsername(),
                appointment.getId().toString(),
                appointment.getAppointmentTime().toString()
            );
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إيميل الإلغاء: " + e.getMessage());
        }
    }
    
    private void sendApprovalEmail(Appointment appointment) {
        try {
            emailService.sendFinalApprovalEmail(
                appointment.getClient().getEmail(),
                appointment.getClient().getUsername(),
                appointment.getId().toString(),
                appointment.getAppointmentTime().toString(),
                appointment.getService().getName(),
                "الإدارة"
            );
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إيميل الموافقة: " + e.getMessage());
        }
    }
    
    private void sendRejectionEmail(Appointment appointment, String reason) {
        try {
            emailService.sendRejectionEmail(
                appointment.getClient().getEmail(),
                appointment.getClient().getUsername(),
                appointment.getId().toString(),
                reason
            );
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إيميل الرفض: " + e.getMessage());
        }
    }
    
    
    public List<AppointmentResponse> getClientAppointments(Long clientId) {
        List<Appointment> appointments = appointmentRepository.findByClientId(clientId);
        return appointments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public List<AppointmentResponse> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        return appointments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public List<AppointmentResponse> getPendingAppointments() {
        List<Appointment> appointments = appointmentRepository.findByStatus("PENDING");
        return appointments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public List<AppointmentResponse> getAppointmentsByStatus(String status) {
        List<Appointment> appointments = appointmentRepository.findByStatus(status);
        return appointments.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }
    
    public AppointmentResponse getAppointmentById(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
            .orElseThrow(() -> new RuntimeException("الموعد غير موجود"));
        return convertToResponse(appointment);
    }
    
    
    private AppointmentResponse convertToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
            .id(appointment.getId())
            .clientName(appointment.getClient().getUsername())
            .serviceName(appointment.getService().getName())
            .appointmentTime(appointment.getAppointmentTime())
            .duration(appointment.getDuration())
            .status(appointment.getStatus())
            .price(appointment.getService().getPrice())
            .notes(appointment.getNotes())
            .createdAt(appointment.getCreatedAt())
            .updatedAt(appointment.getUpdatedAt())
            .build();
    }
}