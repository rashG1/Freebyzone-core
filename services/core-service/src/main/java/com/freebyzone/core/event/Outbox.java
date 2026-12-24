package com.freebyzone.core.event;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Repository
public class Outbox {

    private static final long ONE_SENDER_AT_A_TIME = 8_082_001;

    private final JdbcClient jdbc;
    private final JsonMapper mapper;

    public Outbox(JdbcClient jdbc, JsonMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void add(String type, Object event) {
        jdbc.sql("INSERT INTO outbox (event_id, type, body, created_at) VALUES (:eventId, :type, :body, now())")
                .param("eventId", UUID.randomUUID())
                .param("type", type)
                .param("body", mapper.writeValueAsString(event))
                .update();
    }

    boolean lock() {
        return jdbc.sql("SELECT pg_try_advisory_xact_lock(:key)")
                .param("key", ONE_SENDER_AT_A_TIME)
                .query(Boolean.class)
                .single();
    }

    List<WaitingEvent> next(int size) {
        return jdbc.sql("SELECT id, event_id, type, body FROM outbox ORDER BY id LIMIT :size")
                .param("size", size)
                .query(WaitingEvent.class)
                .list();
    }

    void sent(WaitingEvent event) {
        jdbc.sql("DELETE FROM outbox WHERE id = :id").param("id", event.id()).update();
    }
}
