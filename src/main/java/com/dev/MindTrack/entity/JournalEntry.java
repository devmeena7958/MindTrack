package com.dev.MindTrack.entity;

import com.dev.MindTrack.entity.Enums.AnalysisStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Data
public class JournalEntry {

    @Id
    @GeneratedValue
    private UUID id; // ObjectID is used for Mongodb, UUID is for init.sql and mysql

    @NotBlank
    @Column(columnDefinition = "TEXT")
    private String content;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;


    @Enumerated(EnumType.STRING)
    private AnalysisStatus analysisStatus;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
//    @JsonIgnore // this will eliminate the infinite recursion problem when serializing the JournalEntry object to JSON
    @JsonBackReference  // this will show entry only one time
    private User user;

    @OneToOne(
            mappedBy = "journalEntry",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private JournalAnalysis analysis;

    @OneToMany(
            mappedBy = "journalEntry",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<JournalActivity> activities = new ArrayList<>();
}
