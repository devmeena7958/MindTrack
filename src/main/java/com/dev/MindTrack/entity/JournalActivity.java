package com.dev.MindTrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Data
public class JournalActivity {

    @Id
    @GeneratedValue
    private Long UUID;

    private String activity;

    @ManyToOne
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;

    @CreationTimestamp
    private Instant createdAt;

}
