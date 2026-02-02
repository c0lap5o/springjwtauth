package com.c0lap5o.JWTAuthenticationBackend.service;

import com.c0lap5o.JWTAuthenticationBackend.security.service.RateLimitService;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Service
public class RateLimitServiceDevImpl implements RateLimitService {
    //Map to store the buckets
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    // Same limit works for IP or username
    private final Bandwidth limit = Bandwidth.builder()
            .capacity(10)
            .refillGreedy(10, Duration.ofMinutes(1))
            .build();

    public RateLimitServiceDevImpl() {
    }

    @Override
    public boolean isAllowed(String key) { // IP or username
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder().addLimit(limit).build());
        return bucket.tryConsume(1);
    }

    @Override
    public Bucket resolveBucket(String key){
        return Bucket.builder().addLimit(limit).build();
    }


}
