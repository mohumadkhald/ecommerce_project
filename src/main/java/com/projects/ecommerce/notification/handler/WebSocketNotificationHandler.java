package com.projects.ecommerce.notification.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projects.ecommerce.notification.dto.NotificationDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles raw WebSocket connections (non-STOMP) for real-time notifications.
 * Each connection is identified by the userId query parameter:
 * ws://localhost:8080/ws-notifications?userId=5
 */
@Component
@Slf4j
public class WebSocketNotificationHandler extends TextWebSocketHandler {

    private final Map<Integer, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String userIdParam = session.getUri().getQuery();
        if (userIdParam != null && userIdParam.startsWith("userId=")) {
            try {
                Integer userId = Integer.parseInt(userIdParam.split("=")[1]);
                sessions.put(userId, session);
                log.info("WebSocket connection established for user {}: {}", userId, session.getId());
            } catch (NumberFormatException e) {
                log.warn("Invalid userId in WebSocket connection: {}", userIdParam);
            }
        } else {
            log.warn("WebSocket connection without userId: {}", session.getUri());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.entrySet().removeIf(entry -> entry.getValue().getId().equals(session.getId()));
        log.info("WebSocket connection closed: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket transport error: {}", session.getId(), exception);
        sessions.entrySet().removeIf(entry -> entry.getValue().getId().equals(session.getId()));
    }

    /**
     * Send a notification to a specific user via raw WebSocket.
     * @param userId the user ID to send to
     * @param notificationDto the notification data
     */
    public void sendNotification(Integer userId, NotificationDto notificationDto) {
        WebSocketSession session = sessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(notificationDto);
                session.sendMessage(new TextMessage(json));
                log.debug("Sent notification to user {} via WebSocket: {}", userId, json);
            } catch (IOException e) {
                log.error("Failed to send notification to user {} via WebSocket: {}", userId, e.getMessage());
            }
        } else {
            log.debug("User {} is not connected via WebSocket", userId);
        }
    }

    public int getConnectedUsersCount() {
        return sessions.size();
    }
}
