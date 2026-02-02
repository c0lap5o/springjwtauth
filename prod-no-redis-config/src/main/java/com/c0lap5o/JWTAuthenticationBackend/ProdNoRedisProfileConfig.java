package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Annotation-driven configuration for the prod-no-redis profile.
 * Provides an in-memory RateLimitService so no Redis/JCache is required.
 */
@Configuration
@Profile("prod-no-redis")
public class ProdNoRedisProfileConfig {

    @Bean
    public RateLimitService rateLimitService() {
        return new RateLimitServiceInMemmoryImpl();
    }
}
