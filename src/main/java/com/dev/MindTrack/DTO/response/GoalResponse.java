package com.dev.MindTrack.DTO.response;

import com.dev.MindTrack.entity.Enums.GoalCategory;
import com.dev.MindTrack.entity.Enums.GoalStatus;

import java.time.LocalDate;
import java.util.UUID;

public record GoalResponse(
        UUID id,
        String title,
        GoalCategory category,
        LocalDate deadline,
        GoalStatus status,
        Integer progress

) {}
