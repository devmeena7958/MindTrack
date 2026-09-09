package com.dev.MindTrack.controller;

import com.dev.MindTrack.service.WeeklyCoachService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
@RequestMapping("/weekly-coach")
public class WeeklyCoachController {

    private final WeeklyCoachService weeklyCoachService;
 

    @GetMapping("/analysis")
    public String getWeeklyAnalysis(Authentication authentication) {
        return weeklyCoachService.getWeeklyAnalysis(authentication.getName());
    }

//    @GetMapping("/test")
//    public List<SemanticSearchResult> testSemanticSearch(
//            @RequestBody JournalEntryRequest request) {
//
//        float[] queryEmbedding =
//                embeddingService.testEmbedding(request.content());
//
//        List<SemanticSearchResult> journalIds =
//                semanticSearchService.similarSearch(queryEmbedding, userName);
//
//        return journalIds;
//    }


}
