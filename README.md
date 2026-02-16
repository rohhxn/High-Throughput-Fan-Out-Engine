# High-Throughput Fan-Out Engine

A streaming fan-out engine that reads large CSV files, dispatches each record to multiple sinks with per-sink rate limiting, bounded backpressure, retries with exponential backoff, DLQ handling, and periodic metrics. Designed to run under a 512MB heap with streaming I/O.

## Architecture
- **Streaming ingestion:** `CsvStreamer` uses Jackson CSV streaming over a `BufferedInputStream`; no full-file buffering.
- **Dispatch + backpressure:** Each sink has a bounded `ArrayBlockingQueue`; the reader thread blocks when queues are full, providing backpressure.
- **Rate limiting:** Per-sink `RateLimiter` (token spacing) enforces QPS.
- **Retries + DLQ:** `SinkWorker` retries with exponential backoff via `RetryPolicy`; failed records are written to `DlqWriter` as JSON lines.
- **Sinks via Strategy + Factory:** `Sink` interface with REST, gRPC, Message Queue, and Wide-column DB simulated implementations. `SinkFactory` wires them from config.
- **Metrics:** `MetricsRegistry` counts processed, successes, errors, retries; `MetricsReporter` logs every N seconds.
- **CLI:** `Main` supports `run <input.csv> <config.json>`, `status`, `stop` in-process.

## Configuration
See [config/sample-config.json](config/sample-config.json). Fields:
- `sinks[]`: `name`, `type` (REST|GRPC|MESSAGE_QUEUE|WIDE_COLUMN_DB), `target`, `queueCapacity`, `qpsLimit`, `maxRetries`, `baseBackoffMillis`.
- `metricsIntervalSeconds`: reporting cadence.
- `dlqPath`: path for DLQ JSONL file.
- `ingestionParallelism`: reserved for future fan-in parallelism (currently 1 for streaming safety).

`inputCsv` is injected from CLI; config focuses on sink wiring.

## Building
```bash
mvn clean package
```

## Running
```bash
java -Xmx512m -jar target/high-throughput-fan-out-engine-1.0.0.jar run /path/to/input.csv config/sample-config.json
```

## CLI
- `run <input.csv> <config.json>`: start the engine (logs metrics every 5s).
- `status`: show in-process status.
- `stop`: request shutdown.

## Metrics
Logged every 5s: processed total, per-sink successes, errors, retries. Adjust SLF4J level with `-Dorg.slf4j.simpleLogger.defaultLogLevel=info`.

## DLQ
Failed records after max retries are appended as JSONL to the configured `dlqPath`, including the reason and original fields.

## SQL Schema
See [sql/schema.sql](sql/schema.sql) for a Cassandra-like table to back a real wide-column sink.

## Testing
```bash
mvn test
```

## Design Notes
- Virtual threads are used for sink workers and ingestion to keep thread overhead low under high concurrency.
- Backpressure relies on bounded queues; if a sink slows, the reader blocks on `enqueue` and naturally throttles ingestion.
- Rate limiting is time-spacing based to minimize allocations.
- Simulated sink targets (`mock://...`) let tests run without external systems; replace with real endpoints to integrate.

## Example Execution Output
Logs every 5 seconds similar to:
```
INFO Metrics | processed=100000 | success={rest-mock=100000, grpc-mock=100000} | errors={} | retries={}
```

## Prompts
See [Prompts.txt](Prompts.txt).
