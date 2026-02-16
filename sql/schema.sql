-- Example schema for a wide-column style store (Cassandra-like) to back the simulated sink.
-- Not used by tests, provided as reference for a real implementation.
CREATE KEYSPACE IF NOT EXISTS fanout WITH replication = {'class': 'SimpleStrategy', 'replication_factor': '1'};

CREATE TABLE IF NOT EXISTS fanout.records (
    sink text,
    id timeuuid,
    payload map<text, text>,
    PRIMARY KEY (sink, id)
) WITH CLUSTERING ORDER BY (id DESC);
