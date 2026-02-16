package com.fanout.engine.sink.impl;

import java.io.IOException;
import java.time.Duration;

import com.fanout.engine.model.CsvRecord;
import com.fanout.engine.model.SinkType;
import com.fanout.engine.sink.Sink;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RestSink implements Sink {
    private static final MediaType JSON = MediaType.parse("application/json");
    private final String name;
    private final String target;
    private final OkHttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public RestSink(String name, String target) {
        this.name = name;
        this.target = target;
        this.client = new OkHttpClient.Builder()
                .callTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public SinkType type() {
        return SinkType.REST;
    }

    @Override
    public void send(CsvRecord record) throws Exception {
        if (target.startsWith("mock://")) {
            Thread.sleep(5);
            return;
        }
        String payload = mapper.writeValueAsString(record.getFields());
        RequestBody body = RequestBody.create(payload, JSON);
        Request request = new Request.Builder().url(target).post(body).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("REST sink failed with status " + response.code());
            }
        }
    }
}
