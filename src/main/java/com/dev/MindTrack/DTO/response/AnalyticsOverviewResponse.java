package com.dev.MindTrack.DTO.response;

public record AnalyticsOverviewResponse(

        long totalEntries,

        Double averageSentiment,

        Double averageEnergy,

        String mostCommonEmotion,

        long currentStreak

) {
}