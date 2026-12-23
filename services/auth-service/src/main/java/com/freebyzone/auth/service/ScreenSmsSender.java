package com.freebyzone.auth.service;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "freebyzone.auth.sms-provider", havingValue = "screen")
public class ScreenSmsSender implements SmsSender {

    private static final Logger log = LoggerFactory.getLogger(ScreenSmsSender.class);

    public ScreenSmsSender() {
        log.warn("SMS test mode is on. Phone codes are shown to anyone who asks. Never use this in production.");
    }

    @Override
    public void send(String phone, String message) {
        log.info("Test mode: no SMS was sent");
    }

    @Override
    public Optional<String> messageForScreen(String message) {
        return Optional.of(message);
    }
}
