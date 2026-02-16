package com.fanout.engine.io;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fanout.engine.model.CsvRecord;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;

public class CsvStreamer implements AutoCloseable {
    private static final Logger log = LoggerFactory.getLogger(CsvStreamer.class);
    private final Path csvPath;
    private final InputStream inputStream;
    private final MappingIterator<Map<String, String>> iterator;

    public CsvStreamer(Path csvPath) throws IOException {
        this.csvPath = csvPath;
        CsvMapper mapper = new CsvMapper();
        CsvSchema schema = CsvSchema.emptySchema().withHeader().withColumnReordering(true).withSkipFirstDataRow(false);
        this.inputStream = new BufferedInputStream(Files.newInputStream(csvPath));
        this.iterator = mapper.readerFor(Map.class)
                .with(schema.withSkipFirstDataRow(false))
                .readValues(this.inputStream);
    }

    public void stream(Consumer<CsvRecord> consumer) throws IOException {
        try {
            while (iterator.hasNext()) {
                Map<String, String> row = iterator.next();
                consumer.accept(new CsvRecord(row));
            }
        } catch (Exception e) {
            log.error("CSV streaming failed for {}", csvPath, e);
            if (e instanceof IOException io) {
                throw io;
            }
            throw new IOException("CSV streaming failed", e);
        }
    }

    @Override
    public void close() throws IOException {
        try (inputStream) {
            if (iterator != null) {
                iterator.close();
            }
        }
    }
}
