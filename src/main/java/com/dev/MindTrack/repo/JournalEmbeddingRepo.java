package com.dev.MindTrack.repo;


import com.dev.MindTrack.entity.JournalEmbeddings;
import com.dev.MindTrack.DTO.response.SemanticSearchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;



@Repository
public interface JournalEmbeddingRepo extends JpaRepository<JournalEmbeddings, UUID> {

    Optional<JournalEmbeddings> findByJournalEntryId(UUID journalEntryId);

    @Query(value = """
    SELECT
        je.id AS journalEntryId,
        je.content AS content,
        jev.distance AS distance
    FROM journal_entry je
    JOIN (
        SELECT
            je_inner.id AS journal_entry_id,
            jev.embedding <=> CAST(:embedding AS vector) AS distance
        FROM journal_embeddings jev
        JOIN journal_entry je_inner
            ON je_inner.id = jev.journal_entry_id
        JOIN users u
            ON u.id = je_inner.user_id
        WHERE u.user_name = :userName
          AND jev.embedding <=> CAST(:embedding AS vector) < 0.65
        ORDER BY jev.embedding <=> CAST(:embedding AS vector)
        LIMIT :limit
    ) jev
    ON je.id = jev.journal_entry_id
    ORDER BY jev.distance
    """, nativeQuery = true)
    List<SemanticSearchResult> findSimilarJournalIds(
            @Param("embedding") String embedding,
            @Param("userName") String userName,
            @Param("limit") int limit
    );
}