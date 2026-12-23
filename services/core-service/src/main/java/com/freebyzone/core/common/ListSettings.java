package com.freebyzone.core.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "freebyzone.lists")
public record ListSettings(@Min(1) @Max(100) int pageSize) {

    private static final int LAST_PAGE = 1_000;

    public Pageable page(int number) {
        return PageRequest.of(Math.clamp(number, 0, LAST_PAGE), pageSize);
    }
}
