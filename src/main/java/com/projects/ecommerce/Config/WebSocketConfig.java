package com.projects.ecommerce.Config;

import com.projects.ecommerce.notification.handler.WebSocketNotificationHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer, WebSocketConfigurer {

    private final WebSocketNotificationHandler webSocketNotificationHandler;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
        config.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(org.springframework.web.socket.config.annotation.StompEndpointRegistry registry) {
        // STOMP endpoint (for STOMP clients)
        registry.addEndpoint("/ws-notifications")
                .setAllowedOriginPatterns("http://localhost:4200", "https://angular-ecommerc.vercel.app/*", "https://angular-ecommerc.vercel.app");
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // Raw WebSocket handler (for direct WebSocket connections without STOMP)
        registry.addHandler(webSocketNotificationHandler, "/ws-notifications")
                .setAllowedOrigins("http://localhost:4200", "https://angular-ecommerc.vercel.app", "*");
    }
}
