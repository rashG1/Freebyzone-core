package com.freebyzone.core.admin;

import com.freebyzone.core.common.ApiException;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotNull Decision decision,
        @Size(max = 300) String note
) {

    public String checkedNote() {
        boolean empty = note == null || note.isBlank();
        if (empty && (decision == Decision.REFUSE || decision == Decision.SUSPEND)) {
            throw ApiException.badRequest("Write a reason, so the shop knows what to do.");
        }
        return empty ? null : note.strip();
    }
}
