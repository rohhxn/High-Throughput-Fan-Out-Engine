package com.fanout.engine;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.fanout.engine.core.RateLimiter;

public class RateLimiterTest {

    @Test
    void enforcesRate() {
        RateLimiter limiter = new RateLimiter(50); // 50 qps
        long start = System.nanoTime();
        int permits = 20;
        for (int i = 0; i < permits; i++) {
            limiter.acquire();
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        // 20 permits at 50 qps should take at least ~400ms
        assertTrue(elapsedMs >= 300, "Elapsed too short, limiter not applied: " + elapsedMs);
    }
}
