package com.appointment.system.test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailTester implements CommandLineRunner {
    
    @Autowired(required = false)  
    private JavaMailSender mailSender;
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 بدء اختبار الإيميلات...");
        
        if (mailSender == null) {
            System.out.println("⚠️  خدمة الإيميلات غير مفعلة (لا يوجد إنترنت)");
            System.out.println("📧 يمكنك تفعيلها لاحقاً عند توفر إنترنت");
            return;
        }
        
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo("slaamit597@gmail.com");
            message.setSubject("✅ اختبار النظام - الإيميلات شغالة!");
            message.setText("مبروك! نظام الإيميلات يعمل بنجاح 🎉");
            
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل اختبار بنجاح!");
            System.out.println("📧 تم الإرسال إلى: slaamit597@gmail.com");
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال الإيميل (لا يوجد إنترنت)");
            System.err.println("💡 يمكنك اختبار الإيميلات لاحقاً من: http://localhost:8080/email-test");
        }
    }
}