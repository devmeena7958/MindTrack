package com.dev.MindTrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Data
public class JournalAnalysis {

    @Id
    @GeneratedValue
    private UUID id;


    private String primaryEmotion;

    private Integer sentimentScore;

    private Integer energyLevel;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String positiveAspects;

    @Column(columnDefinition = "TEXT")
    private String areasOfConcern;

    @Column(columnDefinition = "TEXT")
    private String suggestion;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", nullable = false, unique = true)
    private JournalEntry journalEntry;

    @CreationTimestamp
    private Instant createdAt;


}
