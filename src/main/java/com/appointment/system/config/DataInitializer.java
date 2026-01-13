package com.appointment.system.config;

import com.appointment.system.entity.User;
import com.appointment.system.entity.LegalService;
import com.appointment.system.entity.WorkSchedule;
import com.appointment.system.repository.UserRepository;
import com.appointment.system.repository.LegalServiceRepository;
import com.appointment.system.repository.WorkScheduleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LegalServiceRepository legalServiceRepository;
    
    @Autowired
    private WorkScheduleRepository workScheduleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User client1 = new User();
            client1.setUsername("أحمد محمد");
            client1.setEmail("ahmad@example.com");
            client1.setPassword(passwordEncoder.encode("123456"));
            client1.setRole("عميل");
            userRepository.save(client1);

            User client2 = new User();
            client2.setUsername("سارة خالد");
            client2.setEmail("sara@example.com");
            client2.setPassword(passwordEncoder.encode("123456"));
            client2.setRole("عميل");
            userRepository.save(client2);

            User lawyer1 = new User();
            lawyer1.setUsername("المحامي علي");
            lawyer1.setEmail("lawyer@example.com");
            lawyer1.setPassword(passwordEncoder.encode("123456"));
            lawyer1.setRole("محامي");
            userRepository.save(lawyer1);

            User admin1 = new User();
            admin1.setUsername("المدير");
            admin1.setEmail("admin@lawfirm.com");
            admin1.setPassword(passwordEncoder.encode("admin123"));
            admin1.setRole("مدير");
            userRepository.save(admin1);

            System.out.println("✅ تم إضافة 4 مستخدمين تجريبيين");
        }

        if (legalServiceRepository.count() == 0) {
            LegalService service1 = new LegalService();
            service1.setName("استشارة قانونية أولية");
            service1.setDescription("مناقشة القضية وتقديم النصح القانوني");
            service1.setDuration(60);  
            service1.setPrice(300.0);
            legalServiceRepository.save(service1);

            LegalService service2 = new LegalService();
            service2.setName("صياغة عقد عمل");
            service2.setDescription("صياغة ومراجعة عقود العمل");
            service2.setDuration(90); 
            service2.setPrice(500.0);
            legalServiceRepository.save(service2);

            LegalService service3 = new LegalService();
            service3.setName("ترافع في المحكمة");
            service3.setDescription("الترافع والدفاع في القضايا المدنية");
            service3.setDuration(120);  
            service3.setPrice(1000.0);
            legalServiceRepository.save(service3);

            System.out.println("✅ تم إضافة 3 خدمات قانونية");
        }
        
        if (workScheduleRepository.count() == 0) {
            String[] days = {"SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY"};
            
            for (String day : days) {
                WorkSchedule schedule = new WorkSchedule();
                schedule.setDayOfWeek(day);
                schedule.setStartTime(LocalTime.of(8, 0)); 
                schedule.setEndTime(LocalTime.of(17, 0));  
                schedule.setIsHoliday(false);
                schedule.setUser(null);
                workScheduleRepository.save(schedule);
            }
            
            WorkSchedule friday = new WorkSchedule();
            friday.setDayOfWeek("FRIDAY");
            friday.setStartTime(LocalTime.of(0, 0));
            friday.setEndTime(LocalTime.of(0, 0));
            friday.setIsHoliday(true);
            workScheduleRepository.save(friday);
            
            WorkSchedule saturday = new WorkSchedule();
            saturday.setDayOfWeek("SATURDAY");
            saturday.setStartTime(LocalTime.of(7, 0));
            saturday.setEndTime(LocalTime.of(5, 0));
            saturday.setIsHoliday(false);
            workScheduleRepository.save(saturday);
            
            Optional<User> lawyer = userRepository.findByUsername("المحامي علي");
            if (lawyer.isPresent()) {
                WorkSchedule lawyerSchedule = new WorkSchedule();
                lawyerSchedule.setDayOfWeek("SUNDAY");
                lawyerSchedule.setStartTime(LocalTime.of(9, 0)); // 9:00 صباحاً
                lawyerSchedule.setEndTime(LocalTime.of(15, 0));  // 3:00 مساءً
                lawyerSchedule.setIsHoliday(false);
                lawyerSchedule.setUser(lawyer.get());
                workScheduleRepository.save(lawyerSchedule);
                
                System.out.println("✅ تم إضافة جدول عمل خاص للمحامي");
            }
            
            System.out.println("✅ تم إضافة جداول عمل تجريبية (7 أيام)");
        }
    }
}