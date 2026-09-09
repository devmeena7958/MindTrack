package com.dev.MindTrack.repo;
import com.dev.MindTrack.entity.JournalActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface JournalActivityRepo extends JpaRepository<JournalActivity, UUID> {

    List<JournalActivity> findByJournalEntry_User_UserName(String userName);

    @Query("""
        SELECT ja
        FROM JournalActivity ja
        JOIN ja.journalEntry je
        WHERE je.user.userName = :username
        AND LOWER(ja.activity) = LOWER(:habit)
        ORDER BY je.createdAt DESC
    """)
    List<JournalActivity> findHabitActivities(
            @Param("username") String username,
            @Param("habit") String habit
    );

    List<JournalActivity> findByJournalEntry_User_UserNameAndJournalEntry_CreatedAtGreaterThanEqualAndJournalEntry_CreatedAtLessThan(
            String userName,
            Instant start,
            Instant end
    );
}

