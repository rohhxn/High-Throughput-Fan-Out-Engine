package com.fanout.engine.core;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class RateLimiter {
    private final double permitsPerSecond;
    private final AtomicLong nextFreeNanos = new AtomicLong(System.nanoTime());
    private final long minIntervalNanos;

    public RateLimiter(double permitsPerSecond) {
        if (permitsPerSecond <= 0) {
            throw new IllegalArgumentException("permitsPerSecond must be > 0");
        }
        this.permitsPerSecond = permitsPerSecond;
        this.minIntervalNanos = (long) (1_000_000_000L / permitsPerSecond);
    }

    public void acquire() {
        while (true) {
            long now = System.nanoTime();
            long expected = nextFreeNanos.get();
            if (now >= expected) {
                long next = now + minIntervalNanos;
                if (nextFreeNanos.compareAndSet(expected, next)) {
                    return;
                }
            } else {
                long sleepNanos = expected - now;
                if (sleepNanos > 0) {
                    try {
                        TimeUnit.NANOSECONDS.sleep(sleepNanos);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }

    public double getPermitsPerSecond() {
        return permitsPerSecond;
    }
}
