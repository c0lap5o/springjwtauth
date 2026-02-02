package com.c0lap5o.JWTAuthenticationBackend;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitServiceInMemmoryImpl implements RateLimitService{
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Same limit works for IP or username
    private final Bandwidth limit = Bandwidth.builder()
            .capacity(60)
            .refillGreedy(1, Duration.ofMinutes(1))
            .build();
    @Override
    public boolean isAllowed(String key) { // IP or username
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder().addLimit(limit).build());
        return bucket.tryConsume(1);
    }

    @Override
    public Bucket resolveBucket(String key){
        return Bucket.builder().addLimit(limit).build();
    }

    public ConsumptionProbe probe(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder().addLimit(limit).build());
        return bucket.tryConsumeAndReturnRemaining(1);
    }
}
