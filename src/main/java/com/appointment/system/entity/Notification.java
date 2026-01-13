package com.appointment.system.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    @Column(name = "message", nullable = false, length = 1000)
    private String message;
    
    @Column(name = "type", nullable = false, length = 50)
    private String type; // INFO, SUCCESS, WARNING, ERROR, APPOINTMENT
    
    @Column(name = "related_entity_type", length = 50)
    private String relatedEntityType; // APPOINTMENT, USER, SERVICE, etc.
    
    @Column(name = "related_entity_id")
    private Long relatedEntityId;
    
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;
    
    @Column(name = "is_important", nullable = false)
    private Boolean isImportant = false;
    
    @Column(name = "action_url", length = 500)
    private String actionUrl;
    
    @Column(name = "icon", length = 100)
    private String icon;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "read_at")
    private LocalDateTime readAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isRead == null) isRead = false;
        if (isImportant == null) isImportant = false;
    }
    
    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
    
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean canBeRead() {
        return !isRead && !isExpired();
    }
    
    public static Notification createQuickNotification(User user, String title, String message, String type) {
        return Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type(type)
            .createdAt(LocalDateTime.now())
            .isRead(false)
            .isImportant(false)
            .build();
    }
    
    public static Notification createImportantNotification(User user, String title, String message) {
        return Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type("IMPORTANT")
            .createdAt(LocalDateTime.now())
            .isRead(false)
            .isImportant(true)
            .build();
    }
    
    public static Notification createAppointmentNotification(User user, Long appointmentId, 
                                                            String title, String message) {
        return Notification.builder()
            .user(user)
            .title(title)
            .message(message)
            .type("APPOINTMENT")
            .relatedEntityType("APPOINTMENT")
            .relatedEntityId(appointmentId)
            .createdAt(LocalDateTime.now())
            .isRead(false)
            .isImportant(true)
            .actionUrl("/appointments/" + appointmentId)
            .icon("📅")
            .build();
    }
}