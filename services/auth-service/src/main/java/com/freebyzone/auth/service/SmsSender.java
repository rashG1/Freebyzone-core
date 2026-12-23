package com.freebyzone.auth.service;

public interface SmsSender {

    void send(String phone, String message);
}
