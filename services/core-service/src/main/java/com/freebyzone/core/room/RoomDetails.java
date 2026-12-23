package com.freebyzone.core.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RoomDetails(
        @NotBlank @Size(min = 2, max = 60) String name,
        @NotBlank @Size(min = 10, max = 500) String about,
        @NotBlank @Pattern(regexp = "^[a-z0-9][a-z0-9-]{1,38}[a-z0-9]$",
                message = "use 3 to 40 small letters, numbers or dashes") String link,
        @NotNull RoomColor color
) {

    public RoomDetails {
        name = name == null ? null : name.strip();
        about = about == null ? null : about.strip();
    }
}
