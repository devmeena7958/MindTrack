package com.dev.MindTrack.DTO.response;

public record HabitResponse(

        String habit,

        long totalOccurrences,

        long daysPerformed,

        double consistency,

        long currentStreak

) {}