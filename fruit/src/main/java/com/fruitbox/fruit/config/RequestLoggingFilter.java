package com.fruitbox.fruit.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Request/Response logging filter for debugging and monitoring.
 * 
 * Logs:
 * - Request ID (unique identifier for request tracing)
 * - HTTP method and endpoint
 * - Response status and duration
 * - Errors if they occur
 */
@Component
@Slf4j
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String REQUEST_ID_MDC = "requestId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        // Generate unique request ID for tracing
        String requestId = request.getHeader(REQUEST_ID_HEADER);
        if (requestId == null || requestId.isEmpty()) {
            requestId = UUID.randomUUID().toString();
        }
        
        // Store in MDC for all logging within this request
        MDC.put(REQUEST_ID_MDC, requestId);
        
        long startTime = System.currentTimeMillis();
        String method = request.getMethod();
        String uri = request.getRequestURI();
        String query = request.getQueryString();
        
        try {
            log.info("→ {} {} {}", method, uri, query != null ? "?" + query : "");
            
            // Add request ID to response headers
            response.setHeader(REQUEST_ID_HEADER, requestId);
            
            filterChain.doFilter(request, response);
            
            long duration = System.currentTimeMillis() - startTime;
            int status = response.getStatus();
            
            // Log response with status code
            if (status >= 400) {
                log.warn("← {} {} {} ({}ms)", method, uri, status, duration);
            } else {
                log.info("← {} {} {} ({}ms)", method, uri, status, duration);
            }
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("✗ {} {} ERROR after {}ms", method, uri, duration, e);
            throw e;
        } finally {
            MDC.remove(REQUEST_ID_MDC);
        }
    }
}
