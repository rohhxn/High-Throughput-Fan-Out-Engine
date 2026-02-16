package com.fanout.engine.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

public class MetricsRegistry {
    private final LongAdder processed = new LongAdder();
    private final Map<String, LongAdder> sinkSuccess = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> sinkErrors = new ConcurrentHashMap<>();
    private final Map<String, LongAdder> sinkRetries = new ConcurrentHashMap<>();

    public void incrementProcessed() {
        processed.increment();
    }

    public void incrementSuccess(String sinkName) {
        sinkSuccess.computeIfAbsent(sinkName, k -> new LongAdder()).increment();
    }

    public void incrementError(String sinkName) {
        sinkErrors.computeIfAbsent(sinkName, k -> new LongAdder()).increment();
    }

    public void incrementRetry(String sinkName) {
        sinkRetries.computeIfAbsent(sinkName, k -> new LongAdder()).increment();
    }

    public long getProcessed() {
        return processed.sum();
    }

    public Map<String, Long> snapshotSuccess() {
        return sinkSuccess.entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }

    public Map<String, Long> snapshotErrors() {
        return sinkErrors.entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }

    public Map<String, Long> snapshotRetries() {
        return sinkRetries.entrySet().stream().collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, e -> e.getValue().sum()));
    }
}
