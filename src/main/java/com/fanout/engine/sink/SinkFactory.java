package com.fanout.engine.sink;

import com.fanout.engine.model.SinkConfig;
import com.fanout.engine.model.SinkType;
import com.fanout.engine.sink.impl.GrpcSink;
import com.fanout.engine.sink.impl.MessageQueueSink;
import com.fanout.engine.sink.impl.RestSink;
import com.fanout.engine.sink.impl.WideColumnDbSink;

public class SinkFactory {
    public Sink create(SinkConfig config) {
        SinkType type = config.getType();
        return switch (type) {
            case REST -> new RestSink(config.getName(), config.getTarget());
            case GRPC -> new GrpcSink(config.getName(), config.getTarget());
            case MESSAGE_QUEUE -> new MessageQueueSink(config.getName(), config.getTarget());
            case WIDE_COLUMN_DB -> new WideColumnDbSink(config.getName(), config.getTarget());
        };
    }
}
