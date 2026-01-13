package com.appointment.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SmartApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartApplication.class, args);
    
        System.out.println("✅ التطبيق شغال على: http://localhost:8081 (HTTP)");
        System.out.println("✅ التطبيق شغال على: https://localhost:8443 (HTTPS)");
        System.out.println("✅ قاعدة البيانات: http://localhost:8081/h2-console");
        System.out.println("⚠️  للاختبار السريع: استخدم http://localhost:8081/ping");
    }
}