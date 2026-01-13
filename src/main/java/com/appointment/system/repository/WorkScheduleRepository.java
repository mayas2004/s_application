package com.appointment.system.repository;

import com.appointment.system.entity.WorkSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Long> {
    List<WorkSchedule> findByUserId(Long userId);
    List<WorkSchedule> findByDayOfWeek(String dayOfWeek);
    List<WorkSchedule> findByUserIdAndDayOfWeek(Long userId, String dayOfWeek);
    List<WorkSchedule> findByIsHoliday(Boolean isHoliday);
}