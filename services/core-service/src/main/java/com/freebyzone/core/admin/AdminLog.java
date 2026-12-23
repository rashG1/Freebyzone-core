package com.freebyzone.core.admin;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class AdminLog {

    private final JdbcClient jdbc;

    public AdminLog(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(UUID adminId, String action, UUID targetId, String note) {
        jdbc.sql("""
                        INSERT INTO admin_actions (admin_id, action, target_id, note, created_at)
                        VALUES (:adminId, :action, :targetId, :note, now())
                        """)
                .param("adminId", adminId)
                .param("action", action)
                .param("targetId", targetId)
                .param("note", note)
                .update();
    }
}
