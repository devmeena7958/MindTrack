package com.dev.MindTrack.service;

import com.dev.MindTrack.CostumException.ResourceNotFoundException;
import com.dev.MindTrack.DTO.response.HabitResponse;
import com.dev.MindTrack.DTO.response.WeeklyDataResponse;
import com.dev.MindTrack.entity.*;
import com.dev.MindTrack.entity.Enums.GoalStatus;
import com.dev.MindTrack.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class WeeklyCoachService {

    private final WeeklyReportRepo weeklyReportRepo;
    private final JournalEntriesRepo journalEntriesRepo;
    private final JournalAnalysisRepo journalAnalysisRepo;
    private final GoalRepo goalRepo;
    private final HabitService habitService;
    private final UserRepo userRepo;
    private final ChatClient chatClient;


    public String getWeeklyAnalysis(String name) {



        User user = userRepo.findByUserName(name);
        if (user==null){
            throw new ResourceNotFoundException("User Not Found");
        }

        LocalDate weekStart = LocalDate.now()
                .with(java.time.DayOfWeek.MONDAY);

        Instant start = weekStart
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();

        Instant end = weekStart
                .plusWeeks(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant();

        Optional<WeeklyReport> existedReport = weeklyReportRepo.findByUserIdAndWeekStart(user.getId(), weekStart);

        if (existedReport.isPresent()){
            return existedReport.get().getReport();
        }

        WeeklyDataResponse weeklyDataResponse = getWeeklyAnalysisResponse(name, start, end);

        String weeklyContext = buildWeeklyContext(weeklyDataResponse);

//
            String report = chatClient
                    .prompt()
                    .system("""
                You are a thoughtful personal weekly coach.

                Analyze the user's weekly journal data, habits,
                and goals.

                Your role is to identify meaningful patterns.

                Include:

                1. Overall weekly summary
                2. Positive patterns
                3. Challenges
                4. Habit observations
                5. Goal observations
                6. One practical recommendation

                Rules:

                - Do not diagnose mental health conditions.
                - Do not make medical claims.
                - Do not invent information.
                - Base observations only on the provided data.
                - Be supportive but honest.
                - Avoid generic motivational advice.
                """)
                    .user(weeklyContext)
                    .call()
                    .content();

        // 8. Save report
        WeeklyReport weeklyReport = new WeeklyReport();

        weeklyReport.setUser(user);
        weeklyReport.setWeekStart(weekStart);
        weeklyReport.setReport(report);

        weeklyReportRepo.save(weeklyReport);

        return report;
    }

    public WeeklyDataResponse getWeeklyAnalysisResponse(String userName, Instant start, Instant end) {

        List<JournalEntry> journalEntries = journalEntriesRepo.findByUser_UserNameAndCreatedAtBetween(userName, start, end);

        List<Goal> goals =
                goalRepo.findByUser_UserNameAndStatus(
                        userName,
                        GoalStatus.ACTIVE
                );

        List<JournalAnalysis> analyses = journalAnalysisRepo.findByJournalEntry_User_UserNameAndCreatedAtBetween(userName, start, end);

        List<HabitResponse> habits = habitService.getWeeklyHabit(userName, start, end);

        return new WeeklyDataResponse(
                journalEntries,
                goals,
                analyses,
                habits);

    }


    public String buildWeeklyContext(WeeklyDataResponse weeklyDataResponse) {


        StringBuilder context = new StringBuilder();


        context.append("""
            CURRENT DATE: %s
            
            WEEKLY DATA:
            
            """.formatted(LocalDate.now()));


        // First line
        context.append("JOURNAL ENTRIES:\n");
        // and after that Loop through journal entries and append to context
        if (weeklyDataResponse.journalEntries().isEmpty()) {
            context.append("There isn't enough journal data this week to generate\n" +
                    "        a meaningful weekly analysis.\n");
        }else {
            for (JournalEntry entry : weeklyDataResponse.journalEntries()) {
                context.append("""
                        Date: %s
                        Entry: %s
                        
                        """.formatted(
                        entry.getCreatedAt()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate(),

                        entry.getContent()
                ));
            }

        }


        context.append("Goals:\n");
        if (weeklyDataResponse.goals().isEmpty()) {
            context.append("No active goals.\n");
        } else {

            for (Goal goal : weeklyDataResponse.goals()) {
                context.append("""
                Goal: %s
                Category: %s
                Status: %s
                Progress: %d%%
                Deadline: %s
                
                """.formatted(
                        goal.getTitle(),
                        goal.getCategory(),
                        goal.getStatus(),
                        goal.getProgress(),
                        goal.getDeadline()
                ));
            }
        }


        context.append("\nHABITS:\n");

        if (weeklyDataResponse.habits().isEmpty()) {
            context.append("No habits tracked this week.\n");
        }else {
            for (HabitResponse habit : weeklyDataResponse.habits()) {

                context.append("""
                        Habit: %s
                        Consistency: %.2f%%
                        Current Streak: %d days
                        Days Performed: %d
                        
                        """.formatted(
                        habit.habit(),
                        habit.consistency(),
                        habit.currentStreak(),
                        habit.daysPerformed()
                ));
            }
        }

        return context.toString();
    }
}