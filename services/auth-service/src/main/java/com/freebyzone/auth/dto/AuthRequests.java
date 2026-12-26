package com.freebyzone.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthRequests {

    private static final String PHONE = "^\\+[1-9]\\d{7,14}$";
    private static final String PHONE_MESSAGE = "must look like +94771234567";

    private AuthRequests() {
    }

    public record SendCode(
            @NotBlank @Pattern(regexp = PHONE, message = PHONE_MESSAGE) String phone) {
    }

    public record Register(
            @NotBlank @Pattern(regexp = PHONE, message = PHONE_MESSAGE) String phone,
            @NotBlank @Pattern(regexp = "^\\d{6}$", message = "must be 6 digits") String code,
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(min = 15, max = 128) String password) {
    }

    public record Login(
            @NotBlank @Size(max = 16) String phone,
            @NotBlank @Size(max = 128) String password) {
    }

    public record AddShopOwner(
            @NotBlank @Pattern(regexp = PHONE, message = PHONE_MESSAGE) String phone) {
    }

    public record RefreshToken(
            @NotBlank @Size(max = 200) String refreshToken) {
    }
}
