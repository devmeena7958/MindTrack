package com.dev.MindTrack.service;

import com.dev.MindTrack.CostumException.AccessDeniedException;
import com.dev.MindTrack.CostumException.RateLimitExceededException;
import com.dev.MindTrack.CostumException.ResourceNotFoundException;
import com.dev.MindTrack.DTO.request.GoalExtraction;
import com.dev.MindTrack.DTO.request.JournalEntryRequest;
import com.dev.MindTrack.DTO.response.AiAnalysisResponse;
import com.dev.MindTrack.DTO.response.JournalEntryResponse;
import com.dev.MindTrack.DTO.response.UserResponse;
import com.dev.MindTrack.entity.*;
import com.dev.MindTrack.entity.Enums.AnalysisStatus;
import com.dev.MindTrack.repo.GoalRepo;
import com.dev.MindTrack.repo.JournalAnalysisRepo;
import com.dev.MindTrack.repo.JournalEntriesRepo;
import com.dev.MindTrack.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JournalEntryService {

    private final JournalEntriesRepo journalEntriesRepo;
    private final UserRepo userRepo;
    private final JournalProcessingService journalProcessingService;
    private final JournalAnalysisRepo journalAnalysisRepo;
    private final GoalRepo goalRepo;
    private final RateLimitService rateLimitService;



    @Transactional
    public JournalEntryResponse createJournalEntry(JournalEntryRequest journalEntry, String userName) {

        User user = userRepo.findByUserName(userName);
        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        if(!rateLimitService.isAllowed(userName)){
            throw new RateLimitExceededException("AI request limit exceeded. Please try again.");
        }



        // save journal Entry
        JournalEntry newJournalEntry = new JournalEntry();
        newJournalEntry.setContent(journalEntry.content());
        newJournalEntry.setUser(user);
        newJournalEntry.setAnalysisStatus(AnalysisStatus.PENDING);
        JournalEntry savedJournalEntry = journalEntriesRepo.saveAndFlush(newJournalEntry);



        // Call AI analysis service asynchronously
        journalProcessingService.processJournalWithAI(savedJournalEntry.getId(), userName);



        return createJournalEntryResponse(savedJournalEntry, null);

    }

    public JournalEntryResponse createJournalEntryResponse(JournalEntry journalEntry, AiAnalysisResponse aiResponse) {

        User user = journalEntry.getUser();
        UserResponse userResponse = new UserResponse(user.getId(), user.getUserName());

        return new JournalEntryResponse(
                journalEntry.getId(),
                journalEntry.getContent(),
                journalEntry.getCreatedAt(),
                journalEntry.getUpdatedAt(),
                userResponse,
                journalEntry.getAnalysisStatus(),
                aiResponse
        );
    }


    public List<JournalEntryResponse> getJournalEntries(String userName) {
        // Implementation for retrieving journal entries
        List<JournalEntry> allJournalEntry =  journalEntriesRepo.findByUserUserName(userName); // Replace with actual retrieval logic

        return allJournalEntry.stream()
                .map(entry -> createJournalEntryResponse(entry, null))
                .toList();
    }



    public JournalEntryResponse getJournalEntry(UUID id, String userName) {

        JournalEntry journalEntry = journalEntriesRepo.findById(id)
                                    .orElseThrow(() -> new ResourceNotFoundException("Journal entry not found"));

        if (!journalEntry.getUser().getUserName().equals(userName)) {
            throw new AccessDeniedException("Access Denied.");
        }
        // get AI analysis
        JournalAnalysis analysis = journalAnalysisRepo.findByJournalEntryId(id)
                        .orElse(null);

        // Get activities from this journal entry
        List<String> activities =
                journalEntry.getActivities()
                        .stream()
                        .map(JournalActivity::getActivity)
                        .toList();

        // Get goals belonging to this user
        List<Goal> goals =
                goalRepo.findByUser_UserName(userName);

        AiAnalysisResponse aiResponse = getAiAnalysisResponse(analysis, activities, goals);

        return createJournalEntryResponse(
                journalEntry,
                aiResponse
        );
    }

    @Transactional
    public void deleteJournalEntry(UUID id, String name) {

        JournalEntry entryById = journalEntriesRepo.findById(id)
                .orElseThrow( () -> new ResourceNotFoundException("Journal entry not found"));

        if (!entryById.getUser().getUserName().equals(name)){
            throw new AccessDeniedException("Unauthorized");
        }

        journalEntriesRepo.delete(entryById);

    }

    private AiAnalysisResponse getAiAnalysisResponse(JournalAnalysis analysis, List<String> activities, List<Goal> goals) {

        AiAnalysisResponse aiResponse = null;

        List<GoalExtraction> goalExtractions =
                goals.stream()
                        .map(goal -> new GoalExtraction(
                                goal.getTitle(),
                                goal.getCategory().name().toLowerCase(),
                                goal.getDeadline()
                        ))
                        .toList();

        if (analysis != null) {

            aiResponse = new AiAnalysisResponse(
                    analysis.getPrimaryEmotion(),
                    analysis.getSentimentScore(),
                    analysis.getEnergyLevel(),
                    analysis.getSummary(),
                    analysis.getPositiveAspects(),
                    analysis.getAreasOfConcern(),
                    analysis.getSuggestion(),
                    activities,
                    goalExtractions
            );
        }
        return aiResponse;
    }
}
