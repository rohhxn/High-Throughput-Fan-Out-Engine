package com.fanout.engine.sink.impl;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkType;
import com.fanout.engine.sink.Sink;

public class GrpcSink implements Sink {
    private final String name;
    private final String target;

    public GrpcSink(String name, String target) {
        this.name = name;
        this.target = target;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public SinkType type() {
        return SinkType.GRPC;
    }

    @Override
    public void send(CsvRecord record) throws Exception {
        // Simulated gRPC call; real implementation would use generated stubs.
        if (target.startsWith("mock://")) {
            Thread.sleep(5);
            return;
        }
        // Placeholder for real gRPC interaction
        Thread.sleep(10);
    }
}
