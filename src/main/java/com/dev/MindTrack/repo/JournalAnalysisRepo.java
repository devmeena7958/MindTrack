package com.dev.MindTrack.repo;

import com.dev.MindTrack.entity.JournalAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JournalAnalysisRepo extends JpaRepository<JournalAnalysis, UUID> {


    Optional<JournalAnalysis> findByJournalEntryId(UUID journalEntryId);


    List<JournalAnalysis> findAllByJournalEntry_User_UserNameOrderByCreatedAtAsc(String userName);

    List<JournalAnalysis> findByJournalEntry_User_UserNameAndCreatedAtBetween(
            String userName,
            Instant start,
            Instant end
    );
}
