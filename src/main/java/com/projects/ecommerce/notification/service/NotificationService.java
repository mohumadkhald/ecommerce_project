package com.projects.ecommerce.notification.service;

import com.projects.ecommerce.notification.dto.NotificationDto;
import com.projects.ecommerce.notification.handler.WebSocketNotificationHandler;
import com.projects.ecommerce.notification.model.Notification;
import com.projects.ecommerce.notification.model.Notification.NotificationType;
import com.projects.ecommerce.notification.repository.NotificationRepository;
import com.projects.ecommerce.user.model.User;
import com.projects.ecommerce.user.repository.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepo userRepo;
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final WebSocketNotificationHandler webSocketNotificationHandler;

    @Transactional
    public NotificationDto createNotification(Integer userId, String title, String message, NotificationType type) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();

        notification = notificationRepository.save(notification);
        
        // Send notification via both STOMP and raw WebSocket
        NotificationDto dto = mapToDto(notification);
        simpMessagingTemplate.convertAndSend("/topic/notifications/" + userId, dto);
        webSocketNotificationHandler.sendNotification(userId, dto);
        
        return dto;
    }

    public Page<NotificationDto> getUserNotifications(Integer userId, int page, int pageSize) {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("createdAt").descending());
        return notificationRepository.findByUserId(userId, pageable).map(this::mapToDto);
    }

    public long getUnreadCount(Integer userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Integer userId, Integer notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only mark your own notifications");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Integer userId) {
        Pageable pageable = PageRequest.of(0, 100);
        notificationRepository.findByUserId(userId, pageable).getContent().forEach(notification -> {
            if (!notification.getIsRead()) {
                notification.setIsRead(true);
                notificationRepository.save(notification);
            }
        });
    }

    @Transactional
    public void deleteNotification(Integer userId, Integer notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(userId)) {
            throw new RuntimeException("You can only delete your own notifications");
        }

        notificationRepository.delete(notification);
    }

    private NotificationDto mapToDto(Notification notification) {
        return NotificationDto.builder()
                .id(notification.getId())
                .title(notification.getTitle())
                .message(notification.getMessage())
                .type(notification.getType())
                .isRead(notification.getIsRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
