package com.c0lap5o.JWTAuthenticationBackend;


import com.c0lap5o.JWTAuthenticationBackend.cache.RedisConfig;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.grid.jcache.JCacheProxyManager;
import org.redisson.config.Config;
import org.redisson.jcache.configuration.RedissonConfiguration;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.cache.CacheManager;
import javax.cache.Caching;

@Configuration
@Profile("prod")
public class RedisConfigProdImpl {

    private final Logger LOG = org.slf4j.LoggerFactory.getLogger(RedisConfigProdImpl.class);
    @Value("${spring.data.redis.host}")
    private String redisHost;
    @Value("${spring.data.redis.port}")
    private String redisPort;

    @Bean
    public Config config(){
        LOG.info("Configuring Redisson for host {}:{}", redisHost, redisPort);
        Config config = new Config();
        config.useSingleServer().setAddress("redis://"+redisHost+":"+redisPort);
        return config;
    }

    @Bean
    public CacheManager cacheManager(Config config){
        javax.cache.CacheManager manager = Caching.getCachingProvider().getCacheManager();
        manager.createCache("cache", RedissonConfiguration.fromConfig(config));
        manager.createCache("rateLimit", RedissonConfiguration.fromConfig(config));
        return manager;
    }

    @Bean
    public ProxyManager<String> proxyManager(CacheManager cacheManager){
        return new JCacheProxyManager<>(cacheManager.getCache("cache"));
    }
}
