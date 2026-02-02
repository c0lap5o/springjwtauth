package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.BandwidthBuilder;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;

import java.time.Duration;
import java.util.function.Supplier;

public class RateLimitServiceRedisImpl implements RateLimitService {

    private final ProxyManager<String> proxyManager;

    public RateLimitServiceRedisImpl(ProxyManager<String> proxyManager) {
        this.proxyManager = proxyManager;
    }

    @Override
    public boolean isAllowed(String key) {
        String cacheKey = "rate:" + key;

        Bucket bucket = resolveBucket(cacheKey);

        return bucket.tryConsume(1); // 10/min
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
