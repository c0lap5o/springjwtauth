package com.c0lap5o.JWTAuthenticationBackend;


import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.AuthEntryPointJwt;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import com.c0lap5o.JWTAuthenticationBackend.security.RateLimitFilter;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationService;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationServiceImpl;
import com.c0lap5o.JWTAuthenticationBackend.service.UserDetailsServiceImpl;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.modelmapper.ModelMapper;
import org.modelmapper.PropertyMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

public class ProdDIBootstrap {
    /*
    private static final Logger LOG = LoggerFactory.getLogger(ProdDIBootstrap.class);

    public void registerBeans(GenericApplicationContext gac) {
        // If you still want WebSecurityConfigPrdImpl / RedisConfigProdImpl imported,
        // make sure they are component-scanned or registered elsewhere.
        new RateLimitBeans().register(gac);
        new AuthBeans().register(gac);
        new UserDetailsBeans().register(gac);
        new ModelMapperBeans().register(gac);
        new WebSecurityConfigPrdImpl(
                gac.getBean(PublicEndpointRegistry.class),
                gac.getBean(UserDetailsServiceImpl.class),
                gac.getBean(AuthEntryPointJwt.class),
                gac.getBean(Environment.class)
        ).registerBeans(gac);
//        new RedisConfigProdImpl().registerBeans(gac);
    }

    private static class RateLimitBeans {
        void register(GenericApplicationContext gac) {
            // Primary: Redis-based rate limiting if ProxyManager is present
            gac.registerBean("rateLimitServiceRedis", RateLimitService.class, () -> {
                try {
                    @SuppressWarnings("unchecked")
                    ProxyManager<String> proxyManager = gac.getBean(ProxyManager.class);
                    return new RateLimitServiceRedisImpl(proxyManager);
                } catch (Exception ex) {
                    // If ProxyManager is not available, fall back to in-memory
                    LOG.warn("ProxyManager not found, falling back to in-memory RateLimitService");
                    return new RateLimitServiceInMemmoryImpl();
                }
            });

            // Note: do not register a second RateLimitService bean to avoid ambiguity when fetching by type
        }
    }

    private static class AuthBeans {
        void register(GenericApplicationContext gac) {
            gac.registerBean(AuthenticationService.class, () ->
                    new AuthenticationServiceImpl(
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

    private static class ModelMapperBeans {
        @SuppressWarnings("unchecked")
        void register(GenericApplicationContext gac) {
            gac.registerBean(ModelMapper.class, () -> {
                ModelMapper mapper = new ModelMapper();
                try {
                    List<PropertyMap<?, ?>> allMappings =
                            (List<PropertyMap<?, ?>>) gac.getBean("allMappings", List.class);
                    allMappings.forEach(mapper::addMappings);
                } catch (Exception e) {
                    // If no mappings bean is defined, just use the plain mapper
                    LOG.warn("No PropertyMap list bean found for ModelMapper; using default configuration");
                }
                return mapper;
            });

            // Ensure RateLimitFilter is available for WebSecurityConfigPrdImpl registration
            gac.registerBean(RateLimitFilter.class, () ->
                    new RateLimitFilter(
                            gac.getBean("rateLimitServiceRedis", RateLimitService.class),
                            gac.getBean(JwtUtils.class)
                    ));
        }
    }

     */
}
