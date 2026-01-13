package com.appointment.system.service;

import com.appointment.system.entity.WorkSchedule;
import com.appointment.system.repository.WorkScheduleRepository;
import com.appointment.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WorkScheduleService {
    
    private final WorkScheduleRepository workScheduleRepository;
    private final UserRepository userRepository;
    
    public boolean isTimeAvailable(String dayOfWeek, LocalTime time, Long lawyerId) {
        List<WorkSchedule> schedules;
        
        if (lawyerId != null) {
            schedules = workScheduleRepository.findByUserIdAndDayOfWeek(lawyerId, dayOfWeek);
        } else {
            schedules = workScheduleRepository.findByDayOfWeek(dayOfWeek);
        }
        
        if (schedules.isEmpty()) {
            return false;
        }
        
        for (WorkSchedule schedule : schedules) {
            if (Boolean.TRUE.equals(schedule.getIsHoliday())) {
                return false;
            }
            
            if (time.isAfter(schedule.getStartTime().minusMinutes(1)) && 
                time.isBefore(schedule.getEndTime())) {
                return true;
            }
        }
        
        return false;
    }
    
    public String getWorkingHours(String dayOfWeek, Long lawyerId) {
        List<WorkSchedule> schedules;
        
        if (lawyerId != null) {
            schedules = workScheduleRepository.findByUserIdAndDayOfWeek(lawyerId, dayOfWeek);
        } else {
            schedules = workScheduleRepository.findByDayOfWeek(dayOfWeek);
        }
        
        if (schedules.isEmpty()) {
            return "لا يوجد جدول عمل لهذا اليوم";
        }
        
        StringBuilder hours = new StringBuilder();
        for (WorkSchedule schedule : schedules) {
            if (Boolean.TRUE.equals(schedule.getIsHoliday())) {
                hours.append("عطلة");
            } else {
                hours.append(schedule.getStartTime())
                     .append(" - ")
                     .append(schedule.getEndTime())
                     .append("، ");
            }
        }
        
        return hours.toString();
    }
    
    public boolean isHoliday(String dayOfWeek) {
        List<WorkSchedule> schedules = workScheduleRepository.findByDayOfWeek(dayOfWeek);
        return schedules.stream()
                .anyMatch(schedule -> Boolean.TRUE.equals(schedule.getIsHoliday()));
    }
    
    public List<WorkSchedule> getAllSchedules() {
        return workScheduleRepository.findAll();
    }
    
    public List<WorkSchedule> getLawyerSchedules(Long lawyerId) {
        return workScheduleRepository.findByUserId(lawyerId);
    }
    
    public WorkSchedule addSchedule(WorkSchedule schedule) {
        if (schedule.getUser() != null && schedule.getUser().getId() != null) {
            userRepository.findById(schedule.getUser().getId())
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));
        }
        
        return workScheduleRepository.save(schedule);
    }
    
    
    public WorkSchedule updateSchedule(Long scheduleId, WorkSchedule updatedSchedule) {
        WorkSchedule schedule = workScheduleRepository.findById(scheduleId)
        .orElseThrow(() -> new RuntimeException("جدول العمل غير موجود"));
        
        if (updatedSchedule.getDayOfWeek() != null) {
            schedule.setDayOfWeek(updatedSchedule.getDayOfWeek());
        }
        
        if (updatedSchedule.getStartTime() != null) {
            schedule.setStartTime(updatedSchedule.getStartTime());
        }
        
        if (updatedSchedule.getEndTime() != null) {
            schedule.setEndTime(updatedSchedule.getEndTime());
        }
        
        if (updatedSchedule.getIsHoliday() != null) {
            schedule.setIsHoliday(updatedSchedule.getIsHoliday());
        }
        
        return workScheduleRepository.save(schedule);
    }
}