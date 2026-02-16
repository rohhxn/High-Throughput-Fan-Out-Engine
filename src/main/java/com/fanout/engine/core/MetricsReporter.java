package com.fanout.engine.core;

import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MetricsReporter {
    private static final Logger log = LoggerFactory.getLogger(MetricsReporter.class);
    private final MetricsRegistry metrics;
    private final ScheduledExecutorService scheduler;
    private final int intervalSeconds;

    public MetricsReporter(MetricsRegistry metrics, ScheduledExecutorService scheduler, int intervalSeconds) {
        this.metrics = metrics;
        this.scheduler = scheduler;
        this.intervalSeconds = intervalSeconds;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(this::report, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    private void report() {
        Map<String, Long> successes = metrics.snapshotSuccess();
        Map<String, Long> errors = metrics.snapshotErrors();
        Map<String, Long> retries = metrics.snapshotRetries();
        log.info("Metrics | processed={} | success={} | errors={} | retries={}",
                metrics.getProcessed(), successes, errors, retries);
    }
}
