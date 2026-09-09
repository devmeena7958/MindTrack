package com.dev.MindTrack.DTO.response;

import java.time.Instant;

public record EmotionTimeline(
        Instant date,
        String emotion,
        Integer sentimentScore

) {
}
