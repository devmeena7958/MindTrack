package com.dev.MindTrack.DTO.response;
import com.dev.MindTrack.entity.Goal;
import com.dev.MindTrack.entity.JournalAnalysis;
import com.dev.MindTrack.entity.JournalEntry;

import java.util.List;

public record WeeklyDataResponse(

        List<JournalEntry> journalEntries,

        List<Goal> goals,

        List<JournalAnalysis> analyses,

        List<HabitResponse> habits
) {
}
