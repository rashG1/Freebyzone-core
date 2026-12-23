package com.freebyzone.core.redemption;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CodeRequest(@NotBlank @Size(max = 20) String code) {
}
