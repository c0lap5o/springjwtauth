package com.c0lap5o.JWTAuthenticationBackend.security;

import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
public class RateLimitFilter implements Filter {

    private final RateLimitService rateLimitService;

    private final JwtUtils jwtUtils;

    public RateLimitFilter(RateLimitService rateLimitService, JwtUtils jwtUtils) {
        this.rateLimitService = rateLimitService;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String path = request.getRequestURI();

        if (path.equals("/api/auth/signin") || path.equals("/api/auth/signup") || path.equals("/api/auth/login")) {
            String ip = StringUtils.hasText(request.getRemoteAddr()) ?  request.getRemoteAddr():clientIp(request);
            if (rateLimitService != null && !rateLimitService.isAllowed(ip)) {
                respond429(response, ip);
                return; // BLOCK - don't continue to auth
            }
        }

        else if (rateLimitService != null) {
            String userId = extractUserIdFromJwt(request);
            if (userId != null && !rateLimitService.isAllowed(userId)) {
                respond429(response, userId);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private String clientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim(); // first hop
        }
        return request.getRemoteAddr();
    }

    private void respond429(HttpServletResponse response, String key) throws IOException {
        response.setStatus(429);
        response.setHeader("X-RateLimit-Remaining", "0");
        response.setContentType("application/json");
        response.getWriter().write("""
            {"error": "Rate limit exceeded for %s", "limit": "10/min"}
            """.formatted(key));
    }
    private String extractUserIdFromJwt(HttpServletRequest req) {
        String authHeader = req.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            return jwtUtils.getUserNameFromJwtToken(token); // userId do JWT

        }
        return null;
    }
}
