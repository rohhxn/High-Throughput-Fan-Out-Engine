package com.fanout.engine.sink.impl;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkType;
import com.fanout.engine.sink.Sink;

public class MessageQueueSink implements Sink {
    private final String name;
    private final String target;
    private final BlockingQueue<CsvRecord> simulatedQueue = new LinkedBlockingQueue<>();

    public MessageQueueSink(String name, String target) {
        this.name = name;
        this.target = target;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public SinkType type() {
        return SinkType.MESSAGE_QUEUE;
    }

    @Override
    public void send(CsvRecord record) throws Exception {
        // Simulate enqueue to message broker
        if (!simulatedQueue.offer(record)) {
            throw new IllegalStateException("Queue full for target " + target);
        }
    }
}
