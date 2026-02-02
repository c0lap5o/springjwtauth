package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.RateLimitFilter;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.AuthEntryPointJwt;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationService;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationServiceImpl;
import com.c0lap5o.JWTAuthenticationBackend.service.UserDetailsServiceImpl;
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

/**
 * Programmatic DI bootstrap for the "prod-no-redis" profile.
 * Mirrors prod/dev bootstraps but forces in-memory rate limiting and does not register Redis beans.
 */
public class ProdNoRedisDIBootstrap {
    /*
    private static final Logger LOG = LoggerFactory.getLogger(ProdNoRedisDIBootstrap.class);

    public void registerBeans(GenericApplicationContext gac) {
        new RateLimitBeans().register(gac);
        new AuthBeans().register(gac);
        new UserDetailsBeans().register(gac);
        new ModelMapperBeans().register(gac);

        // Reuse the prod security config for consistent rules
        new WebSecurityConfigPrdImpl(
                gac.getBean(PublicEndpointRegistry.class),
                gac.getBean(UserDetailsService.class),
                gac.getBean(AuthEntryPointJwt.class),
                gac.getBean(Environment.class)
        ).registerBeans(gac);
    }

    private static class RateLimitBeans {
        void register(GenericApplicationContext gac) {
            // Deterministically use in-memory implementation (no Redis)
            gac.registerBean(RateLimitService.class, RateLimitServiceInMemmoryImpl::new);

            // Expose RateLimitFilter for security registration
            gac.registerBean(RateLimitFilter.class, () ->
                    new RateLimitFilter(
                            gac.getBean(RateLimitService.class),
                            gac.getBean(JwtUtils.class)
                    ));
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
                    LOG.debug("No PropertyMap list bean found for ModelMapper; using default configuration");
                }
                return mapper;
            });
        }
    }

     */
}
