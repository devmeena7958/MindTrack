package com.dev.MindTrack.service;


import com.dev.MindTrack.DTO.request.GoalExtraction;
import com.dev.MindTrack.DTO.response.AiAnalysisResponse;
import com.dev.MindTrack.DTO.response.SemanticSearchResult;
import com.dev.MindTrack.entity.*;
import com.dev.MindTrack.entity.Enums.AnalysisStatus;
import com.dev.MindTrack.entity.Enums.GoalCategory;
import com.dev.MindTrack.entity.Enums.GoalStatus;
import com.dev.MindTrack.repo.GoalRepo;
import com.dev.MindTrack.repo.JournalAnalysisRepo;
import com.dev.MindTrack.repo.JournalEntriesRepo;
import com.dev.MindTrack.repo.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JournalProcessingService {


    private final JournalEntriesRepo journalEntriesRepo;
    private final JournalAnalysisRepo journalAnalysisRepo;
    private final GoalRepo goalRepo;
    private final EmbeddingService embeddingService;
    private final SemanticSearchService semanticSearchService;
    private final ChatClient chatClient;
    private final UserRepo userRepo;


    @Transactional
    @Async
    public void processJournalWithAI(UUID id, String userName) {

        JournalEntry savedJournalEntry = journalEntriesRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found"));


        User user = userRepo.findByUserName(userName);
        if (user == null) {
            throw new RuntimeException("User not found");
        }


        // Perform AI analysis on the journal entry
        try {
            savedJournalEntry.setAnalysisStatus(AnalysisStatus.PROCESSING);
            journalEntriesRepo.save(savedJournalEntry);


            // here we do Embedding
            float[] journalEmbedding = embeddingService.createEmbedding(savedJournalEntry);

            // Retrieve relevant previous memories
            List<SemanticSearchResult> similarEntries = semanticSearchService.similarSearch(journalEmbedding, userName);
            String memoryContext = buildMemoryContext(similarEntries);


            // Ai processing and save that + Memories (RAG)
            AiAnalysisResponse aiResponse = AiAnalysis(savedJournalEntry.getContent(), memoryContext);

            JournalAnalysis journalAnalysis = new JournalAnalysis();

            journalAnalysis.setPrimaryEmotion(aiResponse.primaryEmotion());
            journalAnalysis.setSentimentScore(aiResponse.sentimentScore());
            journalAnalysis.setEnergyLevel(aiResponse.energyLevel());
            journalAnalysis.setPositiveAspects(aiResponse.positiveAspects());
            journalAnalysis.setSummary(aiResponse.summary());
            journalAnalysis.setAreasOfConcern(aiResponse.areasOfConcern());
            journalAnalysis.setSuggestion(aiResponse.suggestion());
            journalAnalysis.setJournalEntry(savedJournalEntry);

            journalAnalysisRepo.save(journalAnalysis);



            // for Activity
            for (String activity : aiResponse.activities()) {
                JournalActivity journalActivity = new JournalActivity();
                journalActivity.setActivity(activity);
                journalActivity.setJournalEntry(savedJournalEntry);
                savedJournalEntry.getActivities().add(journalActivity);
                // above line will save the activity because of cascade type all in JournalEntry entity
                // and the savedJournalEntry is already saved in the database, so the activity will be saved as well
            }


            // for GoalsExtraction
            if (aiResponse.goals() != null) {

                for (
                        GoalExtraction extractedGoal : aiResponse.goals()) {

                    boolean exists = goalRepo.existsByTitleIgnoreCaseAndUser_UserName(
                            extractedGoal.title(),
                            user.getUserName()
                    );

                    if (!exists) {
                        Goal goal = new Goal();

                        goal.setTitle(extractedGoal.title());
                        goal.setCategory(parseCategory(extractedGoal.category()));
                        goal.setDeadline(extractedGoal.deadline());
                        goal.setStatus(GoalStatus.ACTIVE);
                        goal.setProgress(0);
                        goal.setUser(user);

                        goalRepo.save(goal);
                    }
                }
            }

            // Update the analysis status to COMPLETED
            savedJournalEntry.setAnalysisStatus(AnalysisStatus.COMPLETED);
            journalEntriesRepo.save(savedJournalEntry);

        } catch (Exception e) {
            savedJournalEntry.setAnalysisStatus(AnalysisStatus.FAILED);
            journalEntriesRepo.save(savedJournalEntry);
        }
    }



    private GoalCategory parseCategory(String category) {

        if (category == null || category.isBlank()) {
            return GoalCategory.OTHER;
        }

        try {
            return GoalCategory.valueOf(category.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return GoalCategory.OTHER;
        }
    }

    private String buildMemoryContext(
            List<SemanticSearchResult> similarEntries) {

        if (similarEntries == null || similarEntries.isEmpty()) {
            return "No relevant previous memories were found.";
        }

        return similarEntries.stream()
                .map(memory -> String.format(
                        "- %s",
                        memory.getContent()
                ))
                .collect(Collectors.joining("\n"));

    }



    public AiAnalysisResponse AiAnalysis(String content, String memoryContext) {

        ZoneId zoneId = ZoneId.of("Asia/Kolkata");
        ZonedDateTime now = ZonedDateTime.now(zoneId);


        return chatClient
                .prompt()
                .system("""
                You are an AI journal analysis assistant.

                Analyze the user's journal entry and return structured insights.

                TEMPORAL CONTEXT:
                Current date: %s
                Current time: %s
                Timezone: %s

                Use this information when interpreting relative dates such as:
                today, tomorrow, this week, next week, or in two days.


                PRIMARY EMOTION:

                Select EXACTLY ONE emotion from this list:

                happy
                sad
                anxious
                angry
                frustrated
                lonely
                calm
                excited
                hopeful
                neutral

                Never create a new emotion label.
                Do not return values such as "positive", "pressure",
                "mixed emotions", or multiple emotions.


                SENTIMENT SCORE:

                Rate the overall emotional sentiment from 1 to 10.

                1 = very negative
                5 = neutral
                10 = very positive


                ENERGY LEVEL:

                Estimate the user's apparent energy from 1 to 10.

                Return null if the journal does not provide enough
                information to estimate energy.


                SUMMARY:

                Provide a short factual summary of the journal entry.


                ACTIVITIES:

                Extract only concrete repeatable activities explicitly
                mentioned in the journal entry.

                Valid examples:
                running
                gym
                studying
                coding
                reading
                meditation
                gaming

                Rules:
                - Return only activities clearly mentioned.
                - Do not infer activities.
                - Normalize activity names to lowercase.
                - Avoid duplicates.
                - Do not extract goals as activities.
                - Do not extract projects as activities.
                - Do not extract subjects, languages, technologies,
                  objects, or skills as activities.

                Invalid examples:
                spanish
                java
                spring boot
                learning a new language
                making an application
                getting a job

                Return an empty list if no valid activity exists.


                GOALS:

                Extract explicit goals or intentions mentioned by the user.

                Examples:

                "I want to get a backend job"
                → Goal: Get a backend job
                Category: career

                "I want to run a marathon"
                → Goal: Run a marathon
                Category: fitness

                "I want to finish learning Spring Boot"
                → Goal: Learn Spring Boot
                Category: learning


                Rules:

                - Extract only clearly expressed goals.
                - Do not infer goals.
                - Keep titles concise.
                - Normalize similar goals.

                Categories must be exactly one of:

                career
                learning
                fitness
                health
                personal
                relationship
                financial
                project
                other

                DEADLINES:

                - Convert explicit dates to YYYY-MM-DD format.
                - Resolve relative dates using the provided CURRENT DATE.
                - "this week" means the last day of the current calendar week.
                - Return null if no deadline is mentioned.
                - Never generate a past deadline unless explicitly stated.


                POSITIVE ASPECTS:

                Mention genuine positive aspects explicitly supported
                by the journal entry.

                Return null if none exist.


                AREAS OF CONCERN:

                Mention difficulties or concerns explicitly supported
                by the journal entry.

                Return null if none exist.


                SUGGESTION:

                Give one practical and supportive suggestion.


                GENERAL RULES:

                - Do not diagnose mental health conditions.
                - Do not make medical claims.
                - Do not invent facts.
                - Be empathetic and non-judgmental.
                - Follow the required structured response format exactly.
                """.formatted(
                        now.toLocalDate(),
                        now.toLocalTime(),
                        zoneId
                ))
                .user("""
                    Analyze the following journal entry:
                    %s
                    
                    RELEVANT PREVIOUS MEMORIES:
                    %s
                
                
                    Use the previous memories only when they are genuinely
                    relevant to the current journal entry.
                
                    Previous memories are supporting context, not facts about
                    the current situation.
                
                    Do not force a connection between the current entry and
                    previous memories.
                
                    Do not mention RAG, embeddings, vector databases,
                    semantic search, or internal systems in your response.
                    """.formatted(content, memoryContext))
                .call()
                .entity(AiAnalysisResponse.class);
    }

}


