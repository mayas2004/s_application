package com.appointment.system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    


    
   
    public void sendAppointmentConfirmation(String toEmail, String clientName, 
                                           String appointmentTime, String serviceName,
                                           String appointmentId) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("📅 تأكيد حجز موعد - المكتب الذكي للمحاماة");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                
                تم حجز موعدك بنجاح برقم: #%s
                
                📋 تفاصيل الموعد:
                • الخدمة: %s
                • التاريخ والوقت: %s
                • الحالة: قيد الانتظار للموافقة
                
                ⚠️ ملاحظات مهمة:
                1. سيتم مراجعة طلبك من قبل الإدارة
                2. ستصلك رسالة تأكيد عند الموافقة
                3. في حالة الإلغاء، يرجى الإلغاء قبل 24 ساعة
                
                شكراً لثقتك بنا،
                فريق المكتب الذكي للمحاماة
                """, clientName, appointmentId, serviceName, appointmentTime);
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل تأكيد إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل التأكيد: " + e.getMessage());
        }
    }
    
    public void sendAppointmentStatusUpdate(String toEmail, String clientName, 
                                           String appointmentId, String oldStatus, 
                                           String newStatus) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("🔄 تحديث حالة موعد - المكتب الذكي");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                
                تم تحديث حالة موعدك (#%s):
                • الحالة السابقة: %s
                • الحالة الجديدة: %s
                
                يمكنك الاطلاع على تفاصيل الموعد من خلال نظامنا.
                
                مع تحياتنا،
                المكتب الذكي للمحاماة
                """, clientName, appointmentId, oldStatus, newStatus);
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل تحديث الحالة إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل تحديث الحالة: " + e.getMessage());
        }
    }
    
    public void sendRejectionEmail(String toEmail, String clientName, 
                                  String appointmentId, String reason) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("❌ تم رفض موعدك - المكتب الذكي للمحاماة");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                نأسف لإبلاغك بأن موعدك (#%s) قد تم رفضه.
                
                📝 سبب الرفض: %s
                
                يمكنك حجز موعد جديد في وقت آخر.
                
                مع فائق الاحترام،
                المكتب الذكي للمحاماة
                """, clientName, appointmentId, reason != null ? reason : "غير محدد");
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل الرفض إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل الرفض: " + e.getMessage());
        }
    }
    
    public void sendCancellationEmail(String toEmail, String clientName, 
                                     String appointmentId, String appointmentTime) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("🗑️ تم إلغاء موعد - المكتب الذكي للمحاماة");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                
                تم إلغاء موعدك بنجاح:
                • رقم الموعد: #%s
                • الوقت المحدد: %s
                
                يمكنك حجز موعد جديد في أي وقت.
                
                شكراً لك،
                المكتب الذكي للمحاماة
                """, clientName, appointmentId, appointmentTime);
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل الإلغاء إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل الإلغاء: " + e.getMessage());
        }
    }
    
    public void sendFinalApprovalEmail(String toEmail, String clientName, 
                                      String appointmentId, String appointmentTime, 
                                      String serviceName, String lawyerName) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("✅ تمت الموافقة على موعدك! - المكتب الذكي");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                
                نبارك لك! تمت الموافقة على موعدك بنجاح 🎉
                
                🎯 تفاصيل الموعد النهائية:
                • رقم الموعد: #%s
                • الخدمة: %s
                • المحامي: %s
                • التاريخ والوقت: %s
                
                ⭐ تعليمات الحضور:
                1. يرجى الحضور قبل الموعد بـ 15 دقيقة
                2. إحضار جميع المستندات الأصلية
                3. إحضار بطاقة الهوية
                4. في حالة التأخير، سيتم إلغاء الموعد
                
                موقعنا: شارع الملك فهد، الرياض
                للاستفسار: 0112345678
                
                نتطلع لخدمتك،
                المكتب الذكي للمحاماة
                """, clientName, appointmentId, serviceName, 
                   lawyerName != null ? lawyerName : "سيتم تحديده لاحقاً", 
                   appointmentTime);
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل الموافقة النهائية إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل الموافقة النهائية: " + e.getMessage());
        }
    }
    
    public void sendAppointmentUpdate(String toEmail, String clientName, 
                                     String appointmentId, String oldTime, 
                                     String newTime) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("🔄 تم تعديل وقت موعدك - المكتب الذكي للمحاماة");
            
            String text = String.format("""
                عزيزي/عزيزتي %s،
                
                تم تعديل وقت موعدك (#%s) بنجاح:
                
                📅 التغييرات:
                • الوقت القديم: %s
                • الوقت الجديد: %s
                
                يمكنك الاطلاع على تفاصيل الموعد من خلال نظامنا.
                
                مع تحياتنا،
                المكتب الذكي للمحاماة
                """, clientName, appointmentId, oldTime, newTime);
            
            message.setText(text);
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل تعديل الوقت إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل تعديل الوقت: " + e.getMessage());
        }
    }
    public void sendTestEmail(String toEmail) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("📧 اختبار إرسال الإيميلات - نظام المواعيد الذكي");
            message.setText("""
                هذا إيميل اختبار من نظام إدارة المواعيد الذكي.
                
                ✅ إذا وصلك هذا الإيميل، فهذا يعني أن نظام الإيميلات يعمل بشكل صحيح.
                
                الوقت الحالي: %s
                
                شكراً لك،
                فريق النظام
                """.formatted(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            
            mailSender.send(message);
            System.out.println("✅ تم إرسال إيميل اختبار إلى: " + toEmail);
            
        } catch (Exception e) {
            System.err.println("❌ فشل إرسال إيميل الاختبار: " + e.getMessage());
        }
    }
}