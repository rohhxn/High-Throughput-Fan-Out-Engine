package com.fanout.engine.core;

import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanout.engine.model.CsvRecord;
import com.fasterxml.jackson.databind.ObjectMapper;

public class DlqWriter implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(DlqWriter.class);
    private final Writer writer;
    private final ObjectMapper mapper = new ObjectMapper();
    private final Lock lock = new ReentrantLock();

    public DlqWriter(Path path) throws IOException {
        Files.createDirectories(path.getParent() != null ? path.getParent() : path.toAbsolutePath().getParent());
        this.writer = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public void write(CsvRecord record, String reason) {
        lock.lock();
        try {
            Map<String, Object> entry = new HashMap<>();
            entry.put("reason", reason);
            entry.put("record", record.getFields());
            writer.write(mapper.writeValueAsString(entry));
            writer.write(System.lineSeparator());
            writer.flush();
        } catch (IOException e) {
            log.error("Failed to write DLQ entry", e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void close() throws IOException {
        writer.close();
    }
}
