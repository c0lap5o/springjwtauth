package com.c0lap5o.JWTAuthenticationBackend.security;

import com.c0lap5o.JWTAuthenticationBackend.PublicEndpointRegistry;
import com.c0lap5o.JWTAuthenticationBackend.security.config.WebSecurityConfig;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.AuthEntryPointJwt;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.AuthTokenFilter;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.c0lap5o.JWTAuthenticationBackend.session.SessionFilterDevImplementation;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import java.util.List;

/**
 * Configuration class for Spring Security settings.
 * This class enables method security and configures the security filter chain.
 */
@Configuration
@Profile({"dev","test"})
@EnableMethodSecurity(prePostEnabled = true, jsr250Enabled = true)
public class WebSecurityConfigDevImpl implements WebSecurityConfig {
    /**
     * Allowed endpoints marked with Preauthorize and PermitAll Annotations.
     * Collected by PublicEndpointRegistry on a given package
     */
    private final PublicEndpointRegistry publicEndpointRegistry;
    private final Environment env;
    private final HandlerMappingIntrospector introspector;
    private final JwtUtils jwtUtils;
    /**
     * Service class for loading user details.
     */
    private final UserDetailsService userDetailsService;

    /**
     * Handler for unauthorized access attempts.
     */
    private final AuthEntryPointJwt unauthorizedHandler;

    private final MvcRequestMatcher.Builder mvc;

    private final AuthTokenFilter authTokenFilter;

    private final RateLimitService rateLimitService;

        private final SessionFilterDevImplementation sessionFilter;

    @Autowired
        public WebSecurityConfigDevImpl(final PublicEndpointRegistry publicEndpointRegistry,
                                        final Environment env,
                                        final HandlerMappingIntrospector introspector, JwtUtils jwtUtils,
                                        final UserDetailsService userDetailsService,
                                        final AuthEntryPointJwt unauthorizedHandler,
                                        final AuthTokenFilter authTokenFilter,
                                        final RateLimitService rateLimitService,
                                        final SessionFilterDevImplementation sessionFilter) {
        this.publicEndpointRegistry = publicEndpointRegistry;
        this.env = env;
        this.introspector = introspector;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
        this.rateLimitService = rateLimitService;
        this.mvc = mvc(this.introspector);
        this.authTokenFilter = authTokenFilter;
        this.sessionFilter = sessionFilter;

    }


    public MvcRequestMatcher.Builder mvc(HandlerMappingIntrospector introspector) {
        MvcRequestMatcher.Builder builder = new MvcRequestMatcher.Builder(introspector);
        builder.servletPath(""); // use your servlet path; "/" is typical for Boot
        return builder;
    }

    /**
     * Bean to create a DaoAuthenticationProvider instance.
     * This provider uses the UserDetailsServiceImpl and a BCryptPasswordEncoder.
     *
     * @return A DaoAuthenticationProvider instance.
     */
    @Bean
    @Override
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

        // Set the user details service
        authProvider.setUserDetailsService(userDetailsService);

        // Set the password encoder
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    /**
     * Bean to create an AuthenticationManager instance.
     *
     * @param authConfig The AuthenticationConfiguration to get the AuthenticationManager from.
     * @return The AuthenticationManager instance.
     * @throws Exception If any error occurs during the creation of the AuthenticationManager.
     */
    @Bean
    @Override
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Bean to create a PasswordEncoder instance using BCrypt.
     *
     * @return A BCryptPasswordEncoder instance.
     */
    @Bean
    @Override
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = resolveAllowedOrigins();
        if (origins.stream().anyMatch("*"::equals)) {
            configuration.setAllowedOriginPatterns(origins);
        } else {
            configuration.setAllowedOrigins(origins);
        }
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true); // if you want to allow cookies/auth headers

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private List<String> resolveAllowedOrigins() {
        try {
            List<String> origins = Binder.get(env)
                    .bind("app.cors.allowed-origins", Bindable.listOf(String.class))
                    .orElse(null);
            if (origins == null || origins.isEmpty()) {
                // In prod, default to no origins rather than wildcard to be safe
                return List.of();
            }
            return origins;
        } catch (Exception ex) {
            return List.of();
        }
    }

    @Lazy
    @Override
    public RateLimitFilter rateLimitFilter() {
        return new RateLimitFilter(rateLimitService,jwtUtils);

    }



    /**
     * Bean to configure the SecurityFilterChain.
     * This method sets up the security configuration, including CSRF, exception handling, session management, and authorization.
     *
     * @param http The HttpSecurity object to configure.
     * @return The configured SecurityFilterChain.
     * @throws Exception If any error occurs during the configuration.
     */
    @Bean
    @Override
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(e -> e.authenticationEntryPoint(unauthorizedHandler))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.ALWAYS))
                .authorizeHttpRequests(auth -> {
                    // Allow discovered public endpoints
                    for (PublicEndpointRegistry.PublicMapping pm : publicEndpointRegistry.getPublicMappings()) {
                        MvcRequestMatcher matcher = mvc.pattern(pm.pattern());
                        if(pm.method() != null) {
                            matcher.setMethod(pm.method());
                        }
                        auth.requestMatchers(matcher).permitAll();
                    }
                    // DEV tooling
                    auth.requestMatchers("/api/auth/**").permitAll()  // ← AntPathRequestMatcher
                            .requestMatchers("/swagger-ui/**").permitAll()
                            .requestMatchers("/v3/api-docs/**").permitAll()
                            .requestMatchers("/api-docs/**").permitAll()
                            .requestMatchers("/error").permitAll();

                    // ✅ DEPOIS: resto precisa auth
                    //auth.requestMatchers( mvc.pattern("/api/auth/**")).permitAll();
                    //auth.requestMatchers( mvc.pattern( "/swagger-ui/**")).permitAll();
                    //auth.requestMatchers( mvc.pattern("/v3/api-docs/**")).permitAll();
                    //auth.requestMatchers(PathRequest.toH2Console()).permitAll();

                    // Everything else requires auth
                    auth.anyRequest().authenticated();
                })
                .authenticationProvider(authenticationProvider())
                // Ensure rate limiting runs before JWT authentication filter
                .addFilterBefore(rateLimitFilter(), UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(sessionFilter, AuthTokenFilter.class)
                .cors(withDefaults -> withDefaults.configurationSource(corsConfigurationSource()));

        return http.build();

    }

    @Override
    public void registerBeans(GenericApplicationContext gac) { /* no-op for annotation style */ }
}