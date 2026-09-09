package com.dev.MindTrack.DTO.response;

import com.dev.MindTrack.DTO.request.GoalExtraction;

import java.util.List;

public record AiAnalysisResponse(
        String primaryEmotion,
        Integer sentimentScore,
        Integer energyLevel,
        String summary,
        String positiveAspects,
        String areasOfConcern,
        String suggestion,


        List<String> activities,
        List<GoalExtraction> goals

) { }
