package com.dev.MindTrack.DTO.request;

import jakarta.validation.constraints.NotBlank;

public record JournalEntryRequest(
        @NotBlank
        String content
) {
}