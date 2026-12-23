package com.freebyzone.core.shop;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ShopDetails(
        @NotBlank @Size(min = 2, max = 60) String name,
        @NotBlank @Size(min = 10, max = 300) String about,
        @NotBlank @Size(min = 3, max = 120) String place,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "must look like +94771234567") String phone
) {

    public ShopDetails {
        name = name == null ? null : name.strip();
        about = about == null ? null : about.strip();
        place = place == null ? null : place.strip();
    }
}
