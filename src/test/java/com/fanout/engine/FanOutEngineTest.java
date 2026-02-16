package com.fanout.engine;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.fanout.engine.core.FanOutEngine;
import com.fanout.engine.model.EngineConfig;
import com.fanout.engine.model.SinkConfig;
import com.fanout.engine.model.SinkType;

public class FanOutEngineTest {

    private FanOutEngine engine;

    @AfterEach
    void tearDown() {
        if (engine != null) {
            engine.stop();
        }
    }

    @Test
    void processesCsvAndDispatches() throws Exception {
        Path csv = Path.of("src/test/resources/sample.csv");
        List<SinkConfig> sinks = List.of(
                new SinkConfig("rest-mock", SinkType.REST, "mock://rest", 10, 100, 2, 10),
                new SinkConfig("grpc-mock", SinkType.GRPC, "mock://grpc", 10, 100, 2, 10),
                new SinkConfig("mq-mock", SinkType.MESSAGE_QUEUE, "mock://mq", 10, 100, 2, 10),
                new SinkConfig("wide-mock", SinkType.WIDE_COLUMN_DB, "mock://wide", 10, 100, 2, 10)
        );
        EngineConfig config = new EngineConfig(csv, sinks, 5, Path.of("target/test-dlq.log"), 1);
        engine = new FanOutEngine(config);
        engine.start();
        Thread.sleep(1500);
        assertEquals(3, engine.getMetrics().getProcessed());
        assertEquals(3, engine.getMetrics().snapshotSuccess().get("rest-mock"));
        assertEquals(3, engine.getMetrics().snapshotSuccess().get("grpc-mock"));
    }
}
