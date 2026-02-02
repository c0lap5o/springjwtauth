package com.c0lap5o.JWTAuthenticationBackend.DevEngine;

import com.c0lap5o.JWTAuthenticationBackend.DataLoader;
import com.c0lap5o.JWTAuthenticationBackend.PublicEndpointRegistry;
import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.WebSecurityConfigDevImpl;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.AuthEntryPointJwt;
import com.c0lap5o.JWTAuthenticationBackend.security.RateLimitFilter;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationService;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationServiceImpl;
import com.c0lap5o.JWTAuthenticationBackend.service.RateLimitServiceDevImpl;
import com.c0lap5o.JWTAuthenticationBackend.service.UserDetailsServiceImpl;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.servlet.util.matcher.MvcRequestMatcher;
import org.springframework.web.servlet.handler.HandlerMappingIntrospector;

import java.util.List;

public class DevDIBootstrap {
/*
    public void registerBeans(GenericApplicationContext gac) {
        new RateLimitBeans().register(gac);
        new AuthBeans().register(gac);
        new UserDetailsBeans().register(gac);
        new DataLoaderBeans().register(gac);
        new ModelMapperBeans().register(gac);

        // Register security configuration beans similar to prod
        new WebSecurityConfigDevImpl(
                gac.getBean(PublicEndpointRegistry.class),
                gac.getBean(Environment.class),
                gac.getBean(HandlerMappingIntrospector.class),
                gac.getBean(UserDetailsService.class),
                gac.getBean(AuthEntryPointJwt.class),
                gac.getBean(MvcRequestMatcher.Builder.class)
        ).registerBeans(gac);
    }

    private static class RateLimitBeans {
        void register(GenericApplicationContext gac) {
            gac.registerBean(RateLimitService.class, RateLimitServiceDevImpl::new);
        }
    }

    private static class AuthBeans {
        void register(GenericApplicationContext gac) {
            gac.registerBean(AuthenticationService.class, () -> new AuthenticationServiceImpl(
                    gac.getBean(AuthenticationManager.class),
                    gac.getBean(UserRepository.class),
                    gac.getBean(RoleRepository.class),
                    gac.getBean(PasswordEncoder.class),
                    gac.getBean(JwtUtils.class)
            ));
        }
    }

    private static class UserDetailsBeans {
        void register(GenericApplicationContext gac) {
            gac.registerBean(UserDetailsService.class, () ->
                    new UserDetailsServiceImpl(
                            gac.getBean(UserRepository.class),
                            gac.getBean(ModelMapper.class)
                    ));
        }
    }

    private static class DataLoaderBeans {
        void register(GenericApplicationContext gac) {
            gac.registerBean(DataLoader.class, () ->
                    new DataLoader(
                            gac.getBean(UserRepository.class),
                            gac.getBean(PasswordEncoder.class),
                            gac.getBean(RoleRepository.class)
                    ));
        }
    }

    private static class ModelMapperBeans {
        @SuppressWarnings("unchecked")
        void register(GenericApplicationContext gac) {
            // ModelMapper with optional PropertyMap list (same behavior as prod)
            gac.registerBean(ModelMapper.class, () -> {
                ModelMapper mapper = new ModelMapper();
                try {
                    List<PropertyMap<?, ?>> allMappings = (List<PropertyMap<?, ?>>)
                            gac.getBean("allMappings", List.class);
                    allMappings.forEach(mapper::addMappings);
                } catch (Exception e) {
                    // No mapper configuration list provided; proceed with default mapper
                }
                return mapper;
            });

            // Ensure RateLimitFilter is available (mirroring prod)
            gac.registerBean(RateLimitFilter.class, () ->
                    new RateLimitFilter(
                            gac.getBean(RateLimitService.class),
                            gac.getBean(JwtUtils.class)
                    ));
        }
    }

 */


}
