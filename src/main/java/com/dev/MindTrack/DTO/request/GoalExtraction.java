package com.dev.MindTrack.DTO.request;

import java.time.LocalDate;

public record GoalExtraction(

        String title,

        String category,

        LocalDate deadline

) {}