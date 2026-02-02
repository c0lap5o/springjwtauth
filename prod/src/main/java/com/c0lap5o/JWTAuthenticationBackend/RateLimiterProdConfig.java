package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("prod")
public class RateLimiterProdConfig {

    @Bean
    public RateLimitService rateLimitService(org.springframework.beans.factory.ObjectProvider<ProxyManager<String>> proxyManagerProvider) {
        ProxyManager<String> pm = proxyManagerProvider.getIfAvailable();
        if (pm != null) {
            return new RateLimitServiceRedisImpl(pm);
        }
        return new RateLimitServiceInMemmoryImpl();
    }
}
