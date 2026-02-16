package com.fanout.engine.core;

public class RetryPolicy {
    private final int maxRetries;
    private final long baseBackoffMillis;

    public RetryPolicy(int maxRetries, long baseBackoffMillis) {
        if (maxRetries < 0) {
            throw new IllegalArgumentException("maxRetries must be >= 0");
        }
        this.maxRetries = maxRetries;
        this.baseBackoffMillis = baseBackoffMillis;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public long computeBackoffMillis(int attempt) {
        return (long) (baseBackoffMillis * Math.pow(2, attempt));
    }
}
