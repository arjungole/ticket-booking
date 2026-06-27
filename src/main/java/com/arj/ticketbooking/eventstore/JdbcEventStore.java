package com.arj.ticketbooking.eventstore;

import com.arj.ticketbooking.eventing.EventPublisher;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;
import java.sql.ResultSet;
import java.time.Instant;

public class JdbcEventStore implements EventStore {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final EventPublisher publisher;

    public JdbcEventStore(JdbcTemplate jdbc, EventPublisher publisher) {
        this.jdbc = jdbc;
        this.publisher = publisher;
        jdbc.execute("""
            CREATE TABLE IF NOT EXISTS events (
              id UUID PRIMARY KEY,
              aggregate_id UUID,
              sequence_no BIGINT,
              type VARCHAR(200),
              payload CLOB,
              created_at TIMESTAMP
            )
        """);
    }

    @Override
    public void appendEvents(UUID aggregateId, List<Object> events, long expectedVersion) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM events WHERE aggregate_id = ?", Long.class, aggregateId);
        if (count == null) count = 0L;
        if (count != expectedVersion) throw new RuntimeException("Concurrency conflict");
        long seq = count;
        List<Object> appended = new ArrayList<>();
        for (Object e : events) {
            seq++;
            try {
                String payload = mapper.writeValueAsString(e);
                jdbc.update("INSERT INTO events (id, aggregate_id, sequence_no, type, payload, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                        UUID.randomUUID(), aggregateId, seq, e.getClass().getName(), payload, Instant.now());
                appended.add(e);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }
        if (!appended.isEmpty()) publisher.publish(appended);
    }

    @Override
    public List<Object> loadEvents(UUID aggregateId) {
        return jdbc.query("SELECT type, payload FROM events WHERE aggregate_id = ? ORDER BY sequence_no", (ResultSet rs, int rowNum) -> {
            try {
                String type = rs.getString("type");
                String payload = rs.getString("payload");
                Class<?> cls = Class.forName(type);
                return mapper.readValue(payload, cls);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        }, aggregateId);
    }
}
