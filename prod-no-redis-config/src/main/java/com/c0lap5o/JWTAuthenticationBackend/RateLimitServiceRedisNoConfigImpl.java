package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BandwidthBuilder;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import io.github.bucket4j.grid.jcache.JCacheProxyManager;
import org.redisson.api.RedissonClient;
import org.redisson.jcache.configuration.RedissonConfiguration;

import javax.cache.Cache;
import javax.cache.CacheManager;
import javax.cache.Caching;
import java.time.Duration;
import java.util.function.Supplier;

public class RateLimitServiceRedisNoConfigImpl implements RateLimitService {

    private final ProxyManager<String> proxyManager;

    public RateLimitServiceRedisNoConfigImpl(RedissonClient redisClient) {
        CacheManager jCacheCacheManager = Caching.getCachingProvider().getCacheManager();
        Cache<String, byte[]> cache;
        if(jCacheCacheManager.getCache("rateLimit",String.class,byte[].class) == null){
            cache = jCacheCacheManager.createCache("rateLimit", RedissonConfiguration.fromInstance(redisClient));
        }else {
            cache = jCacheCacheManager.getCache("rateLimit",String.class,byte[].class);
        }

        this.proxyManager = new JCacheProxyManager<>(cache);

    }

    @Override
    public boolean isAllowed(String key) {
        String cacheKey = "rate:" + key;
        Bucket bucket = resolveBucket(cacheKey);

        return bucket.tryConsume(1);
    }

    @Override
    public Bucket resolveBucket(String key){
        Supplier<BucketConfiguration> supplier = getConfigSupplierForUser(key);
        return proxyManager.builder().build(key,supplier);
    }

    private Supplier<BucketConfiguration> getConfigSupplierForUser(String userId){
        //Default for all users
        Bandwidth bandwidth = BandwidthBuilder.builder()
                .capacity(10)
                .refillGreedy(10,Duration.ofMinutes(1))
                .build();
        return () -> (BucketConfiguration.builder()
                .addLimit(bandwidth)
                .build());
    }


}
