package com.c0lap5o.JWTAuthenticationBackend.security.config;

import com.c0lap5o.JWTAuthenticationBackend.security.RateLimitFilter;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;


public interface WebSecurityConfig {


    DaoAuthenticationProvider authenticationProvider();


    AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception;

    PasswordEncoder passwordEncoder();

    CorsConfigurationSource corsConfigurationSource();


    RateLimitFilter rateLimitFilter();



    SecurityFilterChain filterChain(HttpSecurity http) throws Exception;

    void registerBeans(GenericApplicationContext gac);

}
