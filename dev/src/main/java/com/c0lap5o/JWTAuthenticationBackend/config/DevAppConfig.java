package com.c0lap5o.JWTAuthenticationBackend.config;

import com.c0lap5o.JWTAuthenticationBackend.DataLoader;
import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import com.c0lap5o.JWTAuthenticationBackend.service.RateLimitServiceDevImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

public class DevAppConfig {
/*
    @Bean
    public RateLimitService rateLimitServiceDev() {
        return new RateLimitServiceDevImpl();
    }

 */
/*
    @Bean
    public DataLoader dataLoader(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 RoleRepository roleRepository) {
        return new DataLoader(userRepository, passwordEncoder, roleRepository);
    }

 */
}
