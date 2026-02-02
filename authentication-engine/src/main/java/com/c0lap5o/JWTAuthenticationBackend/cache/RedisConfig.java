package com.c0lap5o.JWTAuthenticationBackend.cache;

import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.redisson.config.Config;
import org.springframework.context.support.GenericApplicationContext;

import javax.cache.CacheManager;
public interface RedisConfig {
    void registerBeans(GenericApplicationContext gac);

    public Config config();

    public CacheManager cacheManager(Config config);

    public ProxyManager<String> proxyManager(CacheManager cacheManager);

}
