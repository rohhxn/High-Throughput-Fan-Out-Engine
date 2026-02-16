package com.fanout.engine.sink;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkType;

public interface Sink {
    String name();
    SinkType type();
    void send(CsvRecord record) throws Exception;
}
