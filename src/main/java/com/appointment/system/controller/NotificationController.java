package com.appointment.system.controller;

import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.entity.Notification;
import com.appointment.system.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    
    private final NotificationService notificationService;
    
    @PostMapping
    public ResponseEntity<ApiResponse<Notification>> sendNotification(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            String title = (String) request.get("title");
            String message = (String) request.get("message");
            String type = (String) request.getOrDefault("type", "INFO");
            
            Notification notification = notificationService.sendNotification(userId, title, message, type);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال الإشعار", notification)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في إرسال الإشعار: " + e.getMessage()));
        }
    }
    
    @GetMapping("/my-notifications")
    public ResponseEntity<ApiResponse<List<Notification>>> getMyNotifications() {
        try {
            Long userId = getCurrentUserId(); // دالة افتراضية لجلب ID المستخدم الحالي
            List<Notification> notifications = notificationService.getUserNotifications(userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("إشعارات المستخدم", notifications)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في جلب الإشعارات: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<List<Notification>>> getMyUnreadNotifications() {
        try {
            Long userId = getCurrentUserId();
            List<Notification> notifications = notificationService.getUnreadNotifications(userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("الإشعارات غير المقروءة", notifications)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في جلب الإشعارات: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<Notification>> markAsRead(@PathVariable Long notificationId) {
        try {
            Long userId = getCurrentUserId();
            Notification notification = notificationService.markAsRead(notificationId, userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم تحديد الإشعار كمقروء", notification)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في تحديد الإشعار: " + e.getMessage()));
        }
    }
    
    @PutMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<String>> markAllAsRead() {
        try {
            Long userId = getCurrentUserId();
            notificationService.markAllAsRead(userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم تحديد جميع الإشعارات كمقروءة", null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في تحديد الإشعارات: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount() {
        try {
            Long userId = getCurrentUserId();
            long count = notificationService.countUnreadNotifications(userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("عدد الإشعارات غير المقروءة", count)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في عد الإشعارات: " + e.getMessage()));
        }
    }
    

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable Long notificationId) {
        try {
            Long userId = getCurrentUserId();
            notificationService.deleteNotification(notificationId, userId);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم حذف الإشعار", null)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في حذف الإشعار: " + e.getMessage()));
        }
    }
    
    private Long getCurrentUserId() {
        // مؤقتاً نرجع 1 للتجربة
        return 1L;
    }
    @PostMapping("/test")
    public ResponseEntity<ApiResponse<Notification>> testNotification() {
        try {
            Long userId = 1L;
            
            Notification notification = Notification.builder()
                .id(999L)
                .title("إشعار اختبار")
                .message("هذا إشعار اختبار من النظام")
                .type("INFO")
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .build();
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إرسال إشعار اختبار", notification)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في إرسال الإشعار: " + e.getMessage()));
        }
    }
}