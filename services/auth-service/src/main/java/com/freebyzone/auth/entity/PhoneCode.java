package com.freebyzone.auth.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "phone_codes")
public class PhoneCode {

    @Id
    private String phone;

    private String codeHash;
    private int attempts;
    private Instant sentAt;
    private Instant expiresAt;

    protected PhoneCode() {
    }

    public String getCodeHash() {
        return codeHash;
    }
}
