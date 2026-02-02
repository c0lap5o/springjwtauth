package com.c0lap5o.JWTAuthenticationBackend.security.service;

import io.github.bucket4j.Bucket;

public interface RateLimitService {
    boolean isAllowed(String key);
    Bucket resolveBucket(String key);
}
