package com.fanout.engine.core;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanout.engine.io.CsvStreamer;
import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.EngineConfig;
import com.fanout.engine.model.SinkConfig;
import com.fanout.engine.sink.SinkFactory;

public class FanOutEngine implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(FanOutEngine.class);
    private final EngineConfig config;
    private final MetricsRegistry metrics = new MetricsRegistry();
    private final SinkFactory sinkFactory = new SinkFactory();
    private final List<SinkWorker> workers = new ArrayList<>();
    private final ScheduledExecutorService scheduler;
    private final MetricsReporter reporter;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final ExecutorService ingestionExecutor;
    private DlqWriter dlqWriter;

    public FanOutEngine(EngineConfig config) {
        this.config = config;
        this.scheduler = Executors.newScheduledThreadPool(Math.max(2, config.getSinks().size()), Thread.ofVirtual().factory());
        this.reporter = new MetricsReporter(metrics, scheduler, config.getMetricsIntervalSeconds());
        this.ingestionExecutor = Executors.newSingleThreadExecutor(Thread.ofVirtual().factory());
    }

    public void start() throws IOException {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        dlqWriter = new DlqWriter(config.getDlqPath());
        for (SinkConfig sinkCfg : config.getSinks()) {
            SinkWorker worker = new SinkWorker(
                    sinkFactory.create(sinkCfg),
                    sinkCfg,
                    metrics,
                    dlqWriter,
                    scheduler);
            worker.start();
            workers.add(worker);
        }
        reporter.start();
        ingestionExecutor.submit(this::ingest);
        log.info("Engine started with {} sinks", workers.size());
    }

    private void ingest() {
        try (CsvStreamer streamer = new CsvStreamer(config.getInputCsv())) {
            streamer.stream(this::dispatchRecord);
        } catch (IOException e) {
            log.error("Ingestion failed", e);
        } finally {
            stop();
        }
    }

    private void dispatchRecord(CsvRecord record) {
        if (!running.get()) {
            return;
        }
        metrics.incrementProcessed();
        for (SinkWorker worker : workers) {
            try {
                worker.enqueue(record);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                stop();
                return;
            }
        }
    }

    public void stop() {
        if (!running.compareAndSet(true, false)) {
            return;
        }
        workers.forEach(SinkWorker::stop);
        workers.forEach(SinkWorker::close);
        scheduler.shutdownNow();
        ingestionExecutor.shutdownNow();
        try {
            if (dlqWriter != null) {
                dlqWriter.close();
            }
        } catch (IOException e) {
            log.warn("Failed to close DLQ writer", e);
        }
        log.info("Engine stopped");
    }

    public EngineStatus status() {
        return running.get() ? EngineStatus.RUNNING : EngineStatus.STOPPED;
    }

    public MetricsRegistry getMetrics() {
        return metrics;
    }

    @Override
    public void close() {
        stop();
    }
}
