package com.fanout.engine.model;

import java.nio.file.Path;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class EngineConfig {
    private final Path inputCsv;
    private final List<SinkConfig> sinks;
    private final int metricsIntervalSeconds;
    private final Path dlqPath;
    private final int ingestionParallelism;

    @JsonCreator
    public EngineConfig(
            @JsonProperty(value = "inputCsv") Path inputCsv,
            @JsonProperty(value = "sinks", required = true) List<SinkConfig> sinks,
            @JsonProperty(value = "metricsIntervalSeconds", defaultValue = "5") int metricsIntervalSeconds,
            @JsonProperty(value = "dlqPath", defaultValue = "dlq.log") Path dlqPath,
            @JsonProperty(value = "ingestionParallelism", defaultValue = "1") int ingestionParallelism) {
        this.inputCsv = inputCsv;
        this.sinks = sinks;
        this.metricsIntervalSeconds = metricsIntervalSeconds;
        this.dlqPath = dlqPath;
        this.ingestionParallelism = ingestionParallelism;
    }

    public Path getInputCsv() {
        return inputCsv;
    }

    public List<SinkConfig> getSinks() {
        return sinks;
    }

    public int getMetricsIntervalSeconds() {
        return metricsIntervalSeconds;
    }

    public Path getDlqPath() {
        return dlqPath;
    }

    public int getIngestionParallelism() {
        return ingestionParallelism;
    }
}
