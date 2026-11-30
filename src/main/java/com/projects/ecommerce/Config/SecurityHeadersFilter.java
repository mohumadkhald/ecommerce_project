package com.projects.ecommerce.Config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;

/**
 * Adds security headers to all responses and handles rate limiting.
 */
@Component
@RequiredArgsConstructor
public class SecurityHeadersFilter implements Filter {

    private final Environment environment;
    private final RateLimiterInterceptor rateLimiterInterceptor;
    private final RateLimitExceptionHandler rateLimitExceptionHandler;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Skip security headers and rate limiting for WebSocket endpoints
        String uri = httpRequest.getRequestURI();
        if (uri.startsWith("/ws-notifications")) {
            chain.doFilter(request, response);
            return;
        }

        // Apply rate limiting
        try {
            if (!rateLimiterInterceptor.preHandle(httpRequest, this, null)) {
                try {
                    rateLimitExceptionHandler.handleRateLimit(httpRequest, httpResponse, this);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Add security headers only for non-dev profiles
        String[] activeProfiles = environment.getActiveProfiles();
        boolean isDev = Arrays.stream(activeProfiles).anyMatch(p -> p.equals("dev"));

        if (!isDev) {
            httpResponse.setHeader("X-Content-Type-Options", "nosniff");
            httpResponse.setHeader("X-Frame-Options", "DENY");
            httpResponse.setHeader("X-XSS-Protection", "1; mode=block");
            httpResponse.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            httpResponse.setHeader("Content-Security-Policy", "default-src 'self'");
            httpResponse.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            httpResponse.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
        }

        chain.doFilter(request, response);
    }
}
