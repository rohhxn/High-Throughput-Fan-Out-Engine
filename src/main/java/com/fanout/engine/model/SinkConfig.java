package com.fanout.engine.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SinkConfig {
    private final String name;
    private final SinkType type;
    private final String target;
    private final int queueCapacity;
    private final double qpsLimit;
    private final int maxRetries;
    private final long baseBackoffMillis;

    @JsonCreator
    public SinkConfig(
            @JsonProperty(value = "name", required = true) String name,
            @JsonProperty(value = "type", required = true) SinkType type,
            @JsonProperty(value = "target", required = true) String target,
            @JsonProperty(value = "queueCapacity", defaultValue = "1000") int queueCapacity,
            @JsonProperty(value = "qpsLimit", defaultValue = "100.0") double qpsLimit,
            @JsonProperty(value = "maxRetries", defaultValue = "3") int maxRetries,
            @JsonProperty(value = "baseBackoffMillis", defaultValue = "100") long baseBackoffMillis) {
        this.name = name;
        this.type = type;
        this.target = target;
        this.queueCapacity = queueCapacity;
        this.qpsLimit = qpsLimit;
        this.maxRetries = maxRetries;
        this.baseBackoffMillis = baseBackoffMillis;
    }

    public String getName() {
        return name;
    }

    public SinkType getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    public int getQueueCapacity() {
        return queueCapacity;
    }

    public double getQpsLimit() {
        return qpsLimit;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public long getBaseBackoffMillis() {
        return baseBackoffMillis;
    }
}
