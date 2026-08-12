package com.demosdd.blacklist.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
public class LoggingConfig {

    @Bean
    OncePerRequestFilter structuredLoggingFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(
                    HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                    throws ServletException, IOException {
                String requestId = UUID.randomUUID().toString();
                MDC.put("request_id", requestId);
                MDC.put("action", request.getMethod() + " " + request.getRequestURI());

                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated()) {
                    MDC.put("operator_id", auth.getName());
                }

                try {
                    filterChain.doFilter(request, response);
                } finally {
                    MDC.remove("request_id");
                    MDC.remove("action");
                    MDC.remove("operator_id");
                    MDC.remove("record_id");
                    MDC.remove("br_number");
                }
            }
        };
    }
}
