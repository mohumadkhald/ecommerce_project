package com.projects.ecommerce.notification.controller;

import com.projects.ecommerce.notification.dto.NotificationDto;
import com.projects.ecommerce.notification.service.NotificationService;
import com.projects.ecommerce.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@AllArgsConstructor
@Tag(name = "Notifications", description = "User notification APIs")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get user notifications", description = "Retrieves all notifications for the authenticated user")
    public ResponseEntity<Page<NotificationDto>> getNotifications(
            @RequestHeader("Authorization") String jwtToken,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        Page<NotificationDto> notifications = notificationService.getUserNotifications(userId, page, pageSize);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    @Operation(summary = "Get unread count", description = "Retrieves the number of unread notifications")
    public ResponseEntity<Long> getUnreadCount(@RequestHeader("Authorization") String jwtToken) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(count);
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark as read", description = "Marks a notification as read")
    public ResponseEntity<Void> markAsRead(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer notificationId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        notificationService.markAsRead(userId, notificationId);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all as read", description = "Marks all notifications as read")
    public ResponseEntity<Void> markAllAsRead(@RequestHeader("Authorization") String jwtToken) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{notificationId}")
    @Operation(summary = "Delete notification", description = "Deletes a notification")
    public ResponseEntity<Void> deleteNotification(
            @RequestHeader("Authorization") String jwtToken,
            @PathVariable Integer notificationId) {
        Integer userId = userService.findUserIdByJwt(jwtToken);
        notificationService.deleteNotification(userId, notificationId);
        return ResponseEntity.ok().build();
    }
}
