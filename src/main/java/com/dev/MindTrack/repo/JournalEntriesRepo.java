package com.dev.MindTrack.repo;


import com.dev.MindTrack.entity.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface    JournalEntriesRepo extends JpaRepository<JournalEntry, UUID> {
    List<JournalEntry> findByUserUserName(String userName);

    List<JournalEntry> findByUser_UserNameAndCreatedAtBetween(
            String userName,
            Instant start,
            Instant end
    );
}
