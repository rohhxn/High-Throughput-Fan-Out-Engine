package com.fanout.engine.sink.impl;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkType;
import com.fanout.engine.sink.Sink;

public class WideColumnDbSink implements Sink {
    private final String name;
    private final String target;
    private final Map<Long, Map<String, String>> simulatedStore = new ConcurrentHashMap<>();
    private final AtomicLong id = new AtomicLong();

    public WideColumnDbSink(String name, String target) {
        this.name = name;
        this.target = target;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public SinkType type() {
        return SinkType.WIDE_COLUMN_DB;
    }

    @Override
    public void send(CsvRecord record) throws Exception {
        // Simulated insert
        simulatedStore.put(id.incrementAndGet(), record.getFields());
    }
}
