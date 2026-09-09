package com.dev.MindTrack.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "journal_embeddings")
public class JournalEmbeddings {

    @Id
    @GeneratedValue
    private UUID id;

    @OneToOne
    @JoinColumn(name = "journal_entry_id", nullable = false)
    private JournalEntry journalEntry;


    @Column(name = "embedding", columnDefinition = "vector(768)")
    private float[] embedding;
}