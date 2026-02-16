package com.fanout.engine.core;

import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkConfig;
import com.fanout.engine.sink.Sink;

public class SinkWorker implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(SinkWorker.class);
    private final Sink sink;
    private final RateLimiter rateLimiter;
    private final RetryPolicy retryPolicy;
    private final MetricsRegistry metrics;
    private final DlqWriter dlqWriter;
    private final BlockingQueue<CsvRecord> queue;
    private final ScheduledExecutorService scheduler;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Thread workerThread;

    public SinkWorker(Sink sink, SinkConfig cfg, MetricsRegistry metrics, DlqWriter dlqWriter, ScheduledExecutorService scheduler) {
        this.sink = Objects.requireNonNull(sink);
        this.retryPolicy = new RetryPolicy(cfg.getMaxRetries(), cfg.getBaseBackoffMillis());
        this.rateLimiter = new RateLimiter(cfg.getQpsLimit());
        this.metrics = metrics;
        this.dlqWriter = dlqWriter;
        this.queue = new ArrayBlockingQueue<>(cfg.getQueueCapacity());
        this.scheduler = scheduler;
    }

    public void start() {
        running.set(true);
        workerThread = Thread.ofVirtual().name("sink-worker-" + sink.name()).start(this::runLoop);
    }

    public void enqueue(CsvRecord record) throws InterruptedException {
        queue.put(record);
    }

    private void runLoop() {
        while (running.get() || !queue.isEmpty()) {
            try {
                CsvRecord record = queue.poll(100, TimeUnit.MILLISECONDS);
                if (record == null) {
                    continue;
                }
                rateLimiter.acquire();
                attemptSend(record, 0);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private void attemptSend(CsvRecord record, int attempt) {
        try {
            sink.send(record);
            metrics.incrementSuccess(sink.name());
        } catch (Exception ex) {
            if (attempt < retryPolicy.getMaxRetries()) {
                metrics.incrementRetry(sink.name());
                long backoff = retryPolicy.computeBackoffMillis(attempt);
                scheduler.schedule(() -> attemptSend(record, attempt + 1), backoff, TimeUnit.MILLISECONDS);
            } else {
                metrics.incrementError(sink.name());
                dlqWriter.write(record, "Failed after retries: " + ex.getMessage());
                log.warn("Record sent to DLQ for sink {} after {} attempts", sink.name(), attempt + 1);
            }
        }
    }

    public void stop() {
        running.set(false);
    }

    @Override
    public void close() {
        stop();
        if (workerThread != null) {
            try {
                workerThread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
