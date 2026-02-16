package com.fanout.engine.model;

import java.util.Collections;
import java.util.Map;

public class CsvRecord {
    private final Map<String, String> fields;

    public CsvRecord(Map<String, String> fields) {
        this.fields = Collections.unmodifiableMap(fields);
    }

    public Map<String, String> getFields() {
        return fields;
    }

    @Override
    public String toString() {
        return fields.toString();
    }
}
