package com.ebdp.repair.service;

import com.ebdp.repair.exception.BusinessRuleException;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory sliding-window rate limiter to protect login, password reset,
 * and email verification endpoints from abuse.
 */
@Service
public class RateLimitService {

    private final Map<String, Deque<Instant>> buckets = new ConcurrentHashMap<>();

    public void checkLimit(String key, int maxRequests, long windowSeconds) {
        Instant now = Instant.now();
        Instant cutoff = now.minusSeconds(windowSeconds);
        Deque<Instant> timestamps = buckets.computeIfAbsent(key, k -> new ArrayDeque<>());

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(cutoff)) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                throw new BusinessRuleException("Too many requests. Please wait a few minutes and try again.");
            }
            timestamps.addLast(now);
        }
    }
}
