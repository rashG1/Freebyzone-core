package com.freebyzone.auth.repository;

import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdminLog {

    private final JdbcClient jdbc;

    public AdminLog(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(UUID adminId, String action, UUID targetId) {
        jdbc.sql("""
                        INSERT INTO admin_actions (admin_id, action, target_id, created_at)
                        VALUES (:adminId, :action, :targetId, now())
                        """)
                .param("adminId", adminId)
                .param("action", action)
                .param("targetId", targetId)
                .update();
    }
}
