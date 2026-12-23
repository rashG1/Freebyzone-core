package com.freebyzone.auth.service;

import java.util.Optional;

public interface SmsSender {

    void send(String phone, String message);

    default Optional<String> messageForScreen(String message) {
        return Optional.empty();
    }
}
