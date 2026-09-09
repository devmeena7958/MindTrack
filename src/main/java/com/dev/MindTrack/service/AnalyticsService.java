package com.dev.MindTrack.service;


import com.dev.MindTrack.DTO.response.AnalyticsOverviewResponse;
import com.dev.MindTrack.DTO.response.EmotionTimeline;
import com.dev.MindTrack.entity.JournalAnalysis;
import com.dev.MindTrack.repo.JournalAnalysisRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final JournalAnalysisRepo journalAnalysisRepo;

    public List<EmotionTimeline> getEmotions(String userName) {

        List<JournalAnalysis> fullAnalysis = journalAnalysisRepo.findAllByJournalEntry_User_UserNameOrderByCreatedAtAsc(userName);

        return fullAnalysis.stream()
                .map(analysis -> new EmotionTimeline(
                        analysis.getCreatedAt(),
                        analysis.getPrimaryEmotion(),
                        analysis.getSentimentScore()
                ))
                .toList();
    }



    public AnalyticsOverviewResponse getOverview(String userName) {

        // All EntryAnalysis of the User
        List<JournalAnalysis> fullAnalysis = journalAnalysisRepo.findAllByJournalEntry_User_UserNameOrderByCreatedAtAsc(userName);

        long totalEntries = fullAnalysis.size();

        double  averageSentiment = fullAnalysis.stream()
                .map(JournalAnalysis::getSentimentScore)
                .filter(Objects::nonNull)
                .mapToDouble(Integer::doubleValue)
                .average()
                .orElse(0.0);


        double averageEnergy = fullAnalysis.stream()
                .map(JournalAnalysis::getEnergyLevel)
                .filter(Objects::nonNull)
                .mapToDouble(Integer::doubleValue)
                .average()
                .orElse(0.0);

        String mostCommonEmotion = fullAnalysis.stream()
                .map(JournalAnalysis::getPrimaryEmotion)
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        emotion -> emotion,
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("neutral");


        return new AnalyticsOverviewResponse(
                totalEntries,
                averageSentiment,
                averageEnergy,
                mostCommonEmotion,
                0L // Placeholder for current streak
        );
    }
}
