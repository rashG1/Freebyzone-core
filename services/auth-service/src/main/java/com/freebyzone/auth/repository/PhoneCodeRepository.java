package com.freebyzone.auth.repository;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.freebyzone.auth.entity.PhoneCode;

public interface PhoneCodeRepository extends JpaRepository<PhoneCode, String> {

    @Modifying
    @Query(nativeQuery = true, value = """
            INSERT INTO phone_codes (phone, code_hash, attempts, sent_at, expires_at)
            VALUES (:phone, :codeHash, 0, :now, :expiresAt)
            ON CONFLICT (phone) DO UPDATE
               SET code_hash = excluded.code_hash,
                   attempts = 0,
                   sent_at = excluded.sent_at,
                   expires_at = excluded.expires_at
             WHERE phone_codes.sent_at <= :resendAllowedBefore
            """)
    int saveNewCode(String phone, String codeHash, Instant now, Instant expiresAt, Instant resendAllowedBefore);

    @Modifying
    @Query("""
            UPDATE PhoneCode c SET c.attempts = c.attempts + 1
             WHERE c.phone = :phone AND c.attempts < :maxAttempts AND c.expiresAt > :now
            """)
    int useAttempt(String phone, int maxAttempts, Instant now);
}
