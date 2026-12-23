package com.freebyzone.core.image;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ImageStore {

    private final JdbcClient jdbc;

    public ImageStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public UUID save(UUID roomId, byte[] content) {
        UUID id = UUID.randomUUID();
        jdbc.sql("INSERT INTO images (id, room_id, content, created_at) VALUES (:id, :roomId, :content, now())")
                .param("id", id)
                .param("roomId", roomId)
                .param("content", content)
                .update();
        return id;
    }

    public Optional<byte[]> find(UUID id) {
        return jdbc.sql("SELECT content FROM images WHERE id = :id").param("id", id).query(byte[].class).optional();
    }

    public List<UUID> ofRoom(UUID roomId) {
        return jdbc.sql("SELECT id FROM images WHERE room_id = :roomId ORDER BY created_at, id")
                .param("roomId", roomId)
                .query(UUID.class)
                .list();
    }

    public void delete(UUID roomId, UUID id) {
        jdbc.sql("DELETE FROM images WHERE id = :id AND room_id = :roomId")
                .param("id", id)
                .param("roomId", roomId)
                .update();
    }

    public void deleteAllOf(UUID roomId) {
        jdbc.sql("DELETE FROM images WHERE room_id = :roomId").param("roomId", roomId).update();
    }
}
