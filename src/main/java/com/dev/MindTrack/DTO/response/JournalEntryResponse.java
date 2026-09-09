package com.dev.MindTrack.DTO.response;

import com.dev.MindTrack.entity.Enums.AnalysisStatus;

public record JournalEntryResponse(
        java.util.UUID id,
        String content,
        java.time.Instant createdAt,
        java.time.Instant updatedAt,
        UserResponse user,
        AnalysisStatus analysisStatus,
        AiAnalysisResponse aiResponse) {
}

