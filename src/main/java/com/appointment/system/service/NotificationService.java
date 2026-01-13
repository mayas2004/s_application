package com.appointment.system.service;

import com.appointment.system.dto.NotificationDTO;
import com.appointment.system.entity.Notification;
import com.appointment.system.entity.User;
import com.appointment.system.repository.NotificationRepository;
import com.appointment.system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    
    
    public Notification sendNotification(Long userId, String title, String message, String type) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));
        
        Notification notification = Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type(type)
            .isRead(false)
            .createdAt(LocalDateTime.now())
            .build();
        
        Notification savedNotification = notificationRepository.save(notification);
        
        sendWebSocketNotification(userId, savedNotification);
        
        return savedNotification;
    }
  
    public Notification sendAppointmentNotification(Long userId, String title, String message) {
        return sendNotification(userId, title, message, "APPOINTMENT");
    }
 
    public List<Notification> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
   
    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }
    
 
    public Notification markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("الإشعار غير موجود"));
        
 
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("هذا الإشعار ليس للمستخدم الحالي");
        }
        
        notification.setIsRead(true);
        return notificationRepository.save(notification);
    }
    
  
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = getUnreadNotifications(userId);
        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
        }
        notificationRepository.saveAll(unreadNotifications);
    }

    public long countUnreadNotifications(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }
    
  
    public void deleteNotification(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("الإشعار غير موجود"));
        
        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("لا يمكن حذف إشعار ليس لك");
        }
        
        notificationRepository.delete(notification);
    }
    
  
     
    private void sendWebSocketNotification(Long userId, Notification notification) {
        try {
            String destination = "/topic/user/" + userId;
            
            NotificationDTO notificationDTO = NotificationDTO.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .timestamp(LocalDateTime.now())
                .build();
            
            messagingTemplate.convertAndSend(destination, notificationDTO);
            
        } catch (Exception e) {
            System.out.println("⚠️ فشل إرسال إشعار WebSocket: " + e.getMessage());
        }
    }
    
}