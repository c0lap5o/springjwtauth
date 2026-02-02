package com.c0lap5o.JWTAuthenticationBackend.config;

import com.c0lap5o.JWTAuthenticationBackend.security.RateLimitFilter;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


public class RateLimitingConfig {


    public RateLimitFilter rateLimitFilter(ObjectProvider<RateLimitService> rateLimitServiceProvider, JwtUtils jwtUtils) {
        RateLimitService svc = rateLimitServiceProvider.getIfAvailable();
        return new RateLimitFilter(svc, jwtUtils);
    }
}
