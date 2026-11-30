package com.projects.ecommerce.Config;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Rate Limiter interceptor to prevent abuse of API endpoints.
 * Uses a simple in-memory counter per IP address.
 * For production, consider using Redis-based rate limiting.
 */
@Slf4j
@Component
public class RateLimiterInterceptor implements HandlerInterceptor {

    private static final int MAX_REQUESTS_PER_MINUTE = 600;
    private static final long WINDOW_SIZE_MS = 60_000; // 1 minute

    private final Map<String, RequestCounter> requestCounters = new ConcurrentHashMap<>();

    public boolean preHandle(HttpServletRequest request, Object handler, org.springframework.web.servlet.HandlerExecutionChain chain) throws Exception {
        String clientIp = getClientIp(request);
        long now = System.currentTimeMillis();

        RequestCounter counter = requestCounters.computeIfAbsent(clientIp, k -> new RequestCounter());

        synchronized (counter) {
            if (now - counter.windowStartMs > WINDOW_SIZE_MS) {
                // Reset window
                counter.count.set(0);
                counter.windowStartMs = now;
            }

            if (counter.count.incrementAndGet() > MAX_REQUESTS_PER_MINUTE) {
                log.warn("Rate limit exceeded for IP: {}", clientIp);
                request.setAttribute("rateLimited", true);
                return false;
            }
        }

        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private static class RequestCounter {
        final AtomicInteger count = new AtomicInteger(0);
        volatile long windowStartMs = System.currentTimeMillis();
    }
}
