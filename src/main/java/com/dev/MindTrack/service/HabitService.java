package com.dev.MindTrack.service;


import com.dev.MindTrack.CostumException.ResourceNotFoundException;
import com.dev.MindTrack.DTO.response.HabitResponse;
import com.dev.MindTrack.entity.JournalActivity;
import com.dev.MindTrack.repo.JournalActivityRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HabitService {

    private final JournalActivityRepo journalActivityRepo;


    public List<HabitResponse> getHabits(String userName) {

        List<JournalActivity> activities =
                journalActivityRepo.findByJournalEntry_User_UserName(userName);

        // Group activities by activity name
        Map<String, List<JournalActivity>> groupedActivities =
                activities.stream()
                        .collect(Collectors.groupingBy(
                                activity -> activity.getActivity().toLowerCase()
                        ));

        return groupedActivities.entrySet()
                .stream()

                .filter(entry -> {

                    long uniqueDays = entry.getValue()
                            .stream()
                            .map(activity ->
                                    activity.getJournalEntry()
                                            .getCreatedAt()
                                            .atZone(ZoneId.systemDefault())
                                            .toLocalDate()
                            )
                            .distinct()
                            .count();

                    return uniqueDays >= 3;
                })

                .map(entry ->
                        calculateHabit(
                                entry.getKey(),
                                entry.getValue()
                        )
                )

                .toList();
    }
    private HabitResponse calculateHabit(String habitName, List<JournalActivity> activities) {

        // Total Occurrences - Total times this activity appeared
        long totalOccurrences = activities.size();

        // No. of days (daysPerformed) - Unique days the activity was performed
        Set<LocalDate> performedDates =
                activities.stream()
                        .map(activity ->
                                activity.getJournalEntry()
                                        .getCreatedAt()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate()
                        )
                        .collect(Collectors.toSet());

        long daysPerformed = performedDates.size();



        // Consistency - (daysPerformed / totalDays) * 100
        LocalDate firstDate = performedDates.stream()
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());

        long totalDays =
                ChronoUnit.DAYS.between(
                        firstDate,
                        LocalDate.now()
                ) + 1;

        double consistency = (daysPerformed * 100.0) / totalDays;

         consistency = Math.round(consistency * 100.0) / 100.0;

        long currentStreak = calculateCurrentStreak(performedDates);


        return new HabitResponse(
                habitName,
                totalOccurrences,
                daysPerformed,
                consistency,
                currentStreak
        );
    }

    private long calculateCurrentStreak(Set<LocalDate> performedDates) {
        LocalDate currentDate = LocalDate.now();

        if (!performedDates.contains(currentDate)) {
            currentDate = currentDate.minusDays(1);
        }

        long streak = 0;

        while (performedDates.contains(currentDate)) {
            streak++;
            currentDate = currentDate.minusDays(1);
        }

        return streak;
    }

    public HabitResponse getHabitDetails(String habit, String username) {

        List<JournalActivity> activities =
                journalActivityRepo.findHabitActivities(username, habit);

        if (activities.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Habit not found: " + habit
            );
        }

        return calculateHabit(habit.toLowerCase(), activities);
    }

    public List<HabitResponse> getWeeklyHabit(String userName, Instant start, Instant end) {


        List<JournalActivity> weeklyActivities = journalActivityRepo.
                findByJournalEntry_User_UserNameAndJournalEntry_CreatedAtGreaterThanEqualAndJournalEntry_CreatedAtLessThan(userName,start,end);



        // Group activities by activity name
        Map<String, List<JournalActivity>> groupedActivities =
                weeklyActivities.stream()
                        .collect(Collectors.groupingBy(
                                activity -> activity.getActivity().toLowerCase()
                        ));

        return groupedActivities.entrySet()
                .stream()
                .map(entry ->
                        calculateWeeklyHabit(
                                entry.getKey(),
                                entry.getValue(),
                                end
                        )
                )
                .toList();

    }

    private HabitResponse calculateWeeklyHabit(
            String habitName,
            List<JournalActivity> activities,
            Instant end
    ) {

        // Total occurrences during the week
        long totalOccurrences =
                activities.size();

        // Unique days the habit was performed
        Set<LocalDate> performedDates =
                activities.stream()
                        .map(activity ->
                                activity.getJournalEntry()
                                        .getCreatedAt()
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate()
                        )
                        .collect(Collectors.toSet());

        long daysPerformed =
                performedDates.size();

        // Weekly consistency
        double consistency =
                (daysPerformed * 100.0) / 7;

        consistency =
                Math.round(consistency * 100.0) / 100.0;

        // Last day of the requested week
        LocalDate weekEnd =
                end.atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .minusDays(1);

        long currentStreak =
                calculateStreak(
                        performedDates,
                        weekEnd
                );

        return new HabitResponse(
                habitName,
                totalOccurrences,
                daysPerformed,
                consistency,
                currentStreak
        );
    }


    private long calculateStreak(
            Set<LocalDate> performedDates,
            LocalDate endDate
    ) {

        LocalDate currentDate = endDate;

        // If habit wasn't performed on the last day,
        // start checking from the previous day.
        if (!performedDates.contains(currentDate)) {
            currentDate = currentDate.minusDays(1);
        }

        long streak = 0;

        while (performedDates.contains(currentDate)) {

            streak++;

            currentDate =
                    currentDate.minusDays(1);
        }

        return streak;
    }
}